-- Phase 1 Increment 1b: student access-request + academy activation.
-- Owner decision 2026-12-12: a student provides their email; the academy
-- activates that email; only then is the student given login credentials.
-- There is NO open self-signup access: submitting a request creates no
-- auth user, no profile, and no session.
--
-- Abuse controls at deployment (not expressible in SQL alone): put a
-- captcha (e.g. Turnstile/hCaptcha) and per-IP/per-email rate limiting in
-- front of the public insert endpoint (Edge Function or API route), and
-- alert admins on request-volume spikes. The partial unique index below
-- stops duplicate pending requests for the same email, but it is not a
-- substitute for rate limiting.

create type public.access_request_status as enum
  ('pending', 'approved', 'rejected');

create table public.access_requests (
  id uuid primary key default gen_random_uuid(),
  email text not null
    check (email ~ '^[^@\s]+@[^@\s]+\.[^@\s]+$' and length(email) <= 254),
  full_name text not null check (length(btrim(full_name)) between 1 and 200),
  phone text check (phone is null or length(phone) <= 32),
  message text check (message is null or length(message) <= 2000),
  status public.access_request_status not null default 'pending',
  reviewed_by uuid references public.profiles (id) on delete set null,
  reviewed_at timestamptz,
  approved_profile_id uuid references public.profiles (id) on delete set null,
  created_at timestamptz not null default now()
);

-- One pending request per email (case-insensitive). After approval or
-- rejection the same email may submit a fresh request.
create unique index access_requests_pending_email_unique
  on public.access_requests (lower(email))
  where status = 'pending';
create index access_requests_status_created_idx
  on public.access_requests (status, created_at);

-- Temporary-password flow support: when the academy issues a temporary
-- password instead of a Supabase invite email, the profile is flagged so
-- the app forces a password change on first login. Cleared server-side
-- after the change; never trusted from the client.
alter table public.profiles
  add column must_change_password boolean not null default false;

-- Guard: lifecycle rules RLS cannot express.
create or replace function public.guard_access_request()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  if tg_op = 'INSERT' then
    -- Requests are born pending and unreviewed, whoever inserts them.
    if new.status <> 'pending'
       or new.reviewed_by is not null
       or new.reviewed_at is not null
       or new.approved_profile_id is not null then
      raise exception 'access requests must start pending and unreviewed'
        using errcode = '42501';
    end if;
    return new;
  end if;

  -- UPDATE: only pending -> approved/rejected, exactly once.
  if old.status <> 'pending' then
    raise exception 'access request already reviewed'
      using errcode = '42501';
  end if;
  if new.status not in ('approved', 'rejected') then
    raise exception 'access request must be approved or rejected'
      using errcode = '42501';
  end if;
  -- Submitted details are immutable; review may not rewrite them.
  if new.id is distinct from old.id
     or new.email is distinct from old.email
     or new.full_name is distinct from old.full_name
     or new.phone is distinct from old.phone
     or new.message is distinct from old.message
     or new.created_at is distinct from old.created_at then
    raise exception 'submitted access-request details are immutable'
      using errcode = '42501';
  end if;
  -- Reviewer is the caller when there is one (service_role server code
  -- passes the reviewing admin explicitly and is trusted server-side).
  if auth.uid() is not null then
    new.reviewed_by := auth.uid();
  end if;
  if new.reviewed_by is null then
    raise exception 'reviewed_by is required on review'
      using errcode = '42501';
  end if;
  new.reviewed_at := coalesce(new.reviewed_at, now());
  if new.status = 'approved' and new.approved_profile_id is null then
    raise exception 'approval requires approved_profile_id'
      using errcode = '42501';
  end if;
  if new.status = 'rejected' and new.approved_profile_id is not null then
    raise exception 'rejected request cannot link a profile'
      using errcode = '42501';
  end if;
  return new;
end;
$$;

create trigger access_requests_guard
  before insert or update on public.access_requests
  for each row execute function public.guard_access_request();

-- Audit every review decision (append-only audit_log from migration 1/2).
create or replace function public.audit_access_request_review()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  if old.status = 'pending' and new.status in ('approved', 'rejected') then
    insert into public.audit_log (actor_id, action, entity, entity_id, metadata)
    values (
      new.reviewed_by,
      'access_request.' || new.status::text,
      'access_request',
      new.id::text,
      jsonb_build_object(
        'email', new.email,
        'approved_profile_id', new.approved_profile_id
      )
    );
  end if;
  return new;
end;
$$;

create trigger access_requests_audit_review
  after update on public.access_requests
  for each row execute function public.audit_access_request_review();

-- RLS deny-by-default -------------------------------------------------------
alter table public.access_requests enable row level security;

revoke all on public.access_requests from anon, authenticated;
-- Public may only submit a request; they cannot read anything back
-- (no select grant, so no enumeration of who has requested access).
grant insert on public.access_requests to anon;
-- Signed-in users get table privileges, but policies below restrict
-- select/update to academy_admin; student/instructor see zero rows.
grant select, update on public.access_requests to authenticated;
-- No delete grant/policy for anyone via the API: requests are a record.

create policy access_requests_insert_public on public.access_requests
  for insert to anon
  with check (
    status = 'pending'
    and reviewed_by is null
    and reviewed_at is null
    and approved_profile_id is null
  );

create policy access_requests_select_admin on public.access_requests
  for select to authenticated
  using (public.is_admin());

create policy access_requests_update_admin on public.access_requests
  for update to authenticated
  using (public.is_admin())
  with check (public.is_admin());
