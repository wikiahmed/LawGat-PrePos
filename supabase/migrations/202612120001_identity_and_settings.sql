-- Phase 1 Increment 1: identity, roles, academy settings, audit log.
-- One database per academy: no tenant/academy_id columns by design.
-- RLS is deny-by-default: tables have RLS enabled and only the explicit
-- policies in migration 202612120002 grant access.

create extension if not exists pgcrypto;

create type public.app_role as enum ('academy_admin', 'instructor', 'student');

-- One profile per Supabase Auth user.
create table public.profiles (
  id uuid primary key references auth.users (id) on delete cascade,
  email text not null,
  display_name text not null default '',
  role public.app_role not null default 'student',
  is_active boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
create index profiles_role_idx on public.profiles (role);

-- Singleton row (id = 1) holding this academy's branding/config.
create table public.academy_settings (
  id integer primary key check (id = 1),
  academy_slug text not null,
  display_name text not null,
  branding jsonb not null default '{}'::jsonb,
  demo_content boolean not null default true,
  demo_label text not null default
    'DEMO VERSION — This content is for demonstration only. It is not official LAW-GAT material and has not been approved by the academy.',
  feature_flags jsonb not null default '{}'::jsonb,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

-- Append-only audit trail (immutability enforced in migration 202612120002).
create table public.audit_log (
  id bigint generated always as identity primary key,
  actor_id uuid references auth.users (id) on delete set null,
  action text not null,
  entity text not null,
  entity_id text,
  metadata jsonb not null default '{}'::jsonb,
  created_at timestamptz not null default now()
);
create index audit_log_actor_idx on public.audit_log (actor_id);
create index audit_log_created_idx on public.audit_log (created_at);

create or replace function public.touch_updated_at()
returns trigger
language plpgsql
set search_path = ''
as $$
begin
  new.updated_at = now();
  return new;
end;
$$;

create trigger profiles_touch_updated_at
  before update on public.profiles
  for each row execute function public.touch_updated_at();

create trigger academy_settings_touch_updated_at
  before update on public.academy_settings
  for each row execute function public.touch_updated_at();

-- Role of the calling user, or null if unauthenticated/inactive/no profile.
-- SECURITY DEFINER so policies can call it without RLS recursion on profiles.
-- search_path is pinned empty and every object is schema-qualified.
create or replace function public.current_role()
returns public.app_role
language sql
stable
security definer
set search_path = ''
as $$
  select p.role
  from public.profiles p
  where p.id = auth.uid() and p.is_active;
$$;

create or replace function public.is_admin()
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
  select coalesce(public.current_role() = 'academy_admin', false);
$$;

-- New auth users always start as students. Role is NEVER taken from
-- user-supplied metadata (that would be self-service privilege escalation);
-- an academy_admin promotes users afterwards.
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  insert into public.profiles (id, email, display_name, role)
  values (
    new.id,
    coalesce(new.email, ''),
    coalesce(new.raw_user_meta_data ->> 'display_name', ''),
    'student'
  )
  on conflict (id) do nothing;
  return new;
end;
$$;

create trigger on_auth_user_created
  after insert on auth.users
  for each row execute function public.handle_new_user();
