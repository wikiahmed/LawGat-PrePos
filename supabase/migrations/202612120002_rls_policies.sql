-- Phase 1 Increment 1: Row Level Security, deny-by-default.
-- No policy = no access for anon/authenticated. The service_role key
-- (server-only, never in clients) bypasses RLS by Supabase design and must
-- only be used in trusted server code after its own authorization checks.

alter table public.profiles enable row level security;
alter table public.academy_settings enable row level security;
alter table public.audit_log enable row level security;

revoke all on public.profiles, public.academy_settings, public.audit_log from anon;
grant select, insert, update, delete on public.profiles to authenticated;
grant select, insert, update on public.academy_settings to authenticated;
-- audit_log: no update/delete grant at all (append-only).
grant select, insert on public.audit_log to authenticated;
revoke update, delete on public.audit_log from authenticated;

-- profiles -----------------------------------------------------------------
create policy profiles_select_own on public.profiles
  for select to authenticated
  using (id = auth.uid());

create policy profiles_select_staff on public.profiles
  for select to authenticated
  using (public.current_role() in ('academy_admin', 'instructor'));

-- Profile rows are created by the handle_new_user trigger; direct inserts
-- are admin-only (e.g. pre-provisioning), never self-service with a role.
create policy profiles_insert_admin on public.profiles
  for insert to authenticated
  with check (public.is_admin());

create policy profiles_update_own on public.profiles
  for update to authenticated
  using (id = auth.uid())
  with check (id = auth.uid());

create policy profiles_update_admin on public.profiles
  for update to authenticated
  using (public.is_admin())
  with check (public.is_admin());

create policy profiles_delete_admin on public.profiles
  for delete to authenticated
  using (public.is_admin() and id <> auth.uid());

-- Column-level guard RLS cannot express: non-admins may not change their
-- own role, active flag, or email (privilege-escalation defence in depth).
create or replace function public.guard_profile_privileges()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  if auth.uid() is not null and not public.is_admin() then
    if new.role is distinct from old.role
       or new.is_active is distinct from old.is_active
       or new.email is distinct from old.email then
      raise exception 'only academy_admin may change role, is_active, or email'
        using errcode = '42501';
    end if;
  end if;
  return new;
end;
$$;

create trigger profiles_guard_privileges
  before update on public.profiles
  for each row execute function public.guard_profile_privileges();

-- academy_settings ---------------------------------------------------------
-- Branding/demo label must be readable by signed-in clients; writes admin.
create policy academy_settings_select_authenticated on public.academy_settings
  for select to authenticated
  using (true);

create policy academy_settings_insert_admin on public.academy_settings
  for insert to authenticated
  with check (public.is_admin());

create policy academy_settings_update_admin on public.academy_settings
  for update to authenticated
  using (public.is_admin())
  with check (public.is_admin());
-- No delete policy: the singleton cannot be deleted via the API.

-- audit_log ----------------------------------------------------------------
create policy audit_log_select_admin on public.audit_log
  for select to authenticated
  using (public.is_admin());

-- Users may append entries only as themselves; server code using
-- service_role records system actions.
create policy audit_log_insert_self on public.audit_log
  for insert to authenticated
  with check (actor_id = auth.uid());
-- No update/delete policies: denied for everyone via the API.

-- Immutability even for privileged API roles: block UPDATE/DELETE outright.
-- (A database superuser can still drop the trigger; that is an operations
-- control, documented in the report, not something RLS can prevent.)
create or replace function public.forbid_audit_mutation()
returns trigger
language plpgsql
set search_path = ''
as $$
begin
  raise exception 'audit_log is append-only' using errcode = '42501';
end;
$$;

create trigger audit_log_no_update
  before update on public.audit_log
  for each row execute function public.forbid_audit_mutation();

create trigger audit_log_no_delete
  before delete on public.audit_log
  for each row execute function public.forbid_audit_mutation();
