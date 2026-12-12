-- pgTAP RLS tests for a real Supabase project (supabase test db).
-- Mirrors rls_assertions.sql, which is the dependency-free version that was
-- executed locally against PGlite. Keep the two in sync when policies change.
-- Runs inside a transaction and rolls back; fixture UUIDs only.

begin;
create extension if not exists pgtap;
select plan(20);

insert into auth.users (id, email, raw_user_meta_data) values
  ('11111111-1111-1111-1111-111111111111', 'admin@test.local', '{}'),
  ('22222222-2222-2222-2222-222222222222', 'instructor@test.local', '{}'),
  ('33333333-3333-3333-3333-333333333333', 'student-a@test.local', '{}'),
  ('44444444-4444-4444-4444-444444444444', 'student-b@test.local', '{}');
update public.profiles set role = 'academy_admin'
  where id = '11111111-1111-1111-1111-111111111111';
update public.profiles set role = 'instructor'
  where id = '22222222-2222-2222-2222-222222222222';
insert into public.academy_settings (id, academy_slug, display_name)
values (1, 'test-academy', 'Test Academy')
on conflict (id) do nothing;

-- Act as student A.
set local role authenticated;
set local request.jwt.claim.sub = '33333333-3333-3333-3333-333333333333';
select is((select count(*)::int from public.profiles), 1,
  'student reads only own profile');
select is((select count(*)::int from public.audit_log), 0,
  'student cannot read audit log');
select throws_ok(
  $$update public.profiles set role = 'academy_admin'
    where id = '33333333-3333-3333-3333-333333333333'$$,
  '42501', null, 'self role-escalation denied');
select throws_ok(
  $$insert into public.audit_log (actor_id, action, entity)
    values ('11111111-1111-1111-1111-111111111111', 'test.forged', 'profile')$$,
  '42501', null, 'forged audit actor denied');

-- Act as instructor.
reset role;
set local role authenticated;
set local request.jwt.claim.sub = '22222222-2222-2222-2222-222222222222';
select is((select count(*)::int from public.profiles), 4,
  'instructor reads all profiles');
select is((select count(*)::int from public.audit_log), 0,
  'instructor cannot read audit log');

-- Act as academy admin.
reset role;
set local role authenticated;
set local request.jwt.claim.sub = '11111111-1111-1111-1111-111111111111';
select is((select count(*)::int from public.profiles), 4,
  'admin reads all profiles');
select lives_ok(
  $$update public.academy_settings set display_name = 'Test Academy' where id = 1$$,
  'admin updates academy settings');
select throws_ok(
  $$update public.audit_log set action = 'tampered'$$,
  '42501', null, 'audit log update denied (append-only)');
select throws_ok(
  $$delete from public.audit_log$$,
  '42501', null, 'audit log delete denied (append-only)');


-- Access requests (Increment 1b): public submit, admin-only review.
reset role;
set local role anon;
set local request.jwt.claim.sub = '';
select lives_ok(
  $$insert into public.access_requests (id, email, full_name)
    values ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
            'new.student@test.local', 'New Student')$$,
  'anon submits pending access request');
select throws_ok(
  $$insert into public.access_requests (email, full_name)
    values ('NEW.STUDENT@test.local', 'Duplicate')$$,
  '23505', null, 'duplicate pending email denied');
select throws_ok(
  $$insert into public.access_requests (email, full_name, status)
    values ('pre.approved@test.local', 'Sneaky', 'approved')$$,
  '42501', null, 'anon pre-approved insert denied');
select throws_ok(
  $$select count(*) from public.access_requests$$,
  '42501', null, 'anon cannot read access requests');

reset role;
set local role authenticated;
set local request.jwt.claim.sub = '33333333-3333-3333-3333-333333333333';
select is((select count(*)::int from public.access_requests), 0,
  'student cannot read access requests');
set local request.jwt.claim.sub = '22222222-2222-2222-2222-222222222222';
select is((select count(*)::int from public.access_requests), 0,
  'instructor cannot read access requests');

set local request.jwt.claim.sub = '11111111-1111-1111-1111-111111111111';
select is((select count(*)::int from public.access_requests
            where status = 'pending'), 1,
  'admin reads pending access requests');
select throws_ok(
  $$update public.access_requests set status = 'approved'
     where id = 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa'$$,
  '42501', null, 'approval requires approved_profile_id');
select lives_ok(
  $$update public.access_requests
       set status = 'approved',
           approved_profile_id = '44444444-4444-4444-4444-444444444444'
     where id = 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa'$$,
  'admin approves access request');
select throws_ok(
  $$update public.access_requests set status = 'rejected'
     where id = 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa'$$,
  '42501', null, 'double review denied');

select * from finish();
rollback;
