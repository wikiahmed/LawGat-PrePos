-- Plain-SQL RLS assertions (no pgTAP dependency): every check raises
-- 'FAIL: ...' on violation, so a clean run to the final NOTICE = all pass.
-- Run AFTER 00_local_stub.sql (local) + all migrations, as superuser.
-- On a real Supabase project use rls_test.sql (pgTAP) instead; do not run
-- the stub there. Fixed UUIDs are test fixtures only.

-- Seed users (trigger creates student profiles), then promote staff.
insert into auth.users (id, email, raw_user_meta_data) values
  ('11111111-1111-1111-1111-111111111111', 'admin@test.local', '{}'),
  ('22222222-2222-2222-2222-222222222222', 'instructor@test.local', '{}'),
  ('33333333-3333-3333-3333-333333333333', 'student-a@test.local', '{}'),
  ('44444444-4444-4444-4444-444444444444', 'student-b@test.local', '{}'),
  -- Metadata claims admin: must still be created as student.
  ('55555555-5555-5555-5555-555555555555', 'sneaky@test.local', '{"role":"academy_admin"}');

update public.profiles set role = 'academy_admin'
  where id = '11111111-1111-1111-1111-111111111111';
update public.profiles set role = 'instructor'
  where id = '22222222-2222-2222-2222-222222222222';

insert into public.academy_settings (id, academy_slug, display_name)
values (1, 'test-academy', 'Test Academy');

do $$
begin
  if (select role from public.profiles
      where id = '55555555-5555-5555-5555-555555555555') <> 'student' then
    raise exception 'FAIL: metadata role claim was honoured at signup';
  end if;
  raise notice 'PASS: new users default to student regardless of metadata';
end;
$$;

-- Student A ----------------------------------------------------------------
set role authenticated;
set request.jwt.claim.sub = '33333333-3333-3333-3333-333333333333';

do $$
declare n integer;
begin
  select count(*) into n from public.profiles;
  if n <> 1 then raise exception 'FAIL: student sees % profiles, expected 1 (own)', n; end if;
  raise notice 'PASS: student reads only own profile';

  select count(*) into n from public.academy_settings;
  if n <> 1 then raise exception 'FAIL: student cannot read academy_settings'; end if;
  raise notice 'PASS: student reads academy settings (branding/demo label)';

  update public.profiles set display_name = 'Student A'
    where id = '33333333-3333-3333-3333-333333333333';
  get diagnostics n = row_count;
  if n <> 1 then raise exception 'FAIL: student cannot update own display_name'; end if;
  raise notice 'PASS: student updates own display_name';

  update public.profiles set display_name = 'hacked'
    where id = '44444444-4444-4444-4444-444444444444';
  get diagnostics n = row_count;
  if n <> 0 then raise exception 'FAIL: student updated another user profile'; end if;
  raise notice 'PASS: cross-user profile update denied (0 rows)';

  begin
    update public.profiles set role = 'academy_admin'
      where id = '33333333-3333-3333-3333-333333333333';
    raise exception 'FAIL: student escalated own role';
  exception when insufficient_privilege then
    raise notice 'PASS: self role-escalation denied';
  end;

  update public.academy_settings set display_name = 'hacked' where id = 1;
  get diagnostics n = row_count;
  if n <> 0 then raise exception 'FAIL: student updated academy_settings'; end if;
  raise notice 'PASS: student cannot update academy settings';

  delete from public.profiles where id = '44444444-4444-4444-4444-444444444444';
  get diagnostics n = row_count;
  if n <> 0 then raise exception 'FAIL: student deleted another profile'; end if;
  raise notice 'PASS: student cannot delete profiles';

  insert into public.audit_log (actor_id, action, entity)
  values ('33333333-3333-3333-3333-333333333333', 'test.action', 'profile');
  raise notice 'PASS: student appends audit entry as self';

  begin
    insert into public.audit_log (actor_id, action, entity)
    values ('11111111-1111-1111-1111-111111111111', 'test.forged', 'profile');
    raise exception 'FAIL: student forged audit actor';
  exception when insufficient_privilege then
    raise notice 'PASS: forged audit actor denied';
  end;

  select count(*) into n from public.audit_log;
  if n <> 0 then raise exception 'FAIL: student reads audit_log (% rows)', n; end if;
  raise notice 'PASS: student cannot read audit log';
end;
$$;
reset role;

-- Instructor ---------------------------------------------------------------
set role authenticated;
set request.jwt.claim.sub = '22222222-2222-2222-2222-222222222222';
do $$
declare n integer;
begin
  select count(*) into n from public.profiles;
  if n <> 5 then raise exception 'FAIL: instructor sees % profiles, expected 5', n; end if;
  raise notice 'PASS: instructor reads all profiles';

  update public.profiles set role = 'academy_admin'
    where id = '33333333-3333-3333-3333-333333333333';
  get diagnostics n = row_count;
  if n <> 0 then raise exception 'FAIL: instructor changed a role'; end if;
  raise notice 'PASS: instructor cannot change roles';

  select count(*) into n from public.audit_log;
  if n <> 0 then raise exception 'FAIL: instructor reads audit_log'; end if;
  raise notice 'PASS: instructor cannot read audit log';
end;
$$;
reset role;

-- Academy admin ------------------------------------------------------------
set role authenticated;
set request.jwt.claim.sub = '11111111-1111-1111-1111-111111111111';
do $$
declare n integer;
begin
  select count(*) into n from public.profiles;
  if n <> 5 then raise exception 'FAIL: admin sees % profiles, expected 5', n; end if;
  raise notice 'PASS: admin reads all profiles';

  update public.profiles set role = 'instructor'
    where id = '55555555-5555-5555-5555-555555555555';
  get diagnostics n = row_count;
  if n <> 1 then raise exception 'FAIL: admin cannot promote a user'; end if;
  update public.profiles set role = 'student'
    where id = '55555555-5555-5555-5555-555555555555';
  raise notice 'PASS: admin promotes/demotes roles';

  update public.academy_settings set display_name = 'Test Academy' where id = 1;
  get diagnostics n = row_count;
  if n <> 1 then raise exception 'FAIL: admin cannot update settings'; end if;
  raise notice 'PASS: admin updates academy settings';

  select count(*) into n from public.audit_log;
  if n < 1 then raise exception 'FAIL: admin cannot read audit log'; end if;
  raise notice 'PASS: admin reads audit log';

  begin
    update public.audit_log set action = 'tampered';
    raise exception 'FAIL: audit_log update allowed';
  exception when insufficient_privilege then
    raise notice 'PASS: audit log update denied (append-only)';
  end;

  begin
    delete from public.audit_log;
    raise exception 'FAIL: audit_log delete allowed';
  exception when insufficient_privilege then
    raise notice 'PASS: audit log delete denied (append-only)';
  end;

  delete from public.profiles where id = '11111111-1111-1111-1111-111111111111';
  get diagnostics n = row_count;
  if n <> 0 then raise exception 'FAIL: admin deleted own profile'; end if;
  raise notice 'PASS: admin cannot delete own profile';
end;
$$;
reset role;

-- Anonymous ----------------------------------------------------------------
set role anon;
set request.jwt.claim.sub = '';
do $$
declare n integer;
begin
  begin
    select count(*) into n from public.profiles;
    if n <> 0 then raise exception 'FAIL: anon reads % profiles', n; end if;
    raise notice 'PASS: anon reads no profiles';
  exception when insufficient_privilege then
    raise notice 'PASS: anon denied on profiles';
  end;
end;
$$;
reset role;


-- Access requests (Increment 1b) -------------------------------------------
-- Public submission: anon may insert a pending request only.
set role anon;
set request.jwt.claim.sub = '';
do $$
begin
  insert into public.access_requests (email, full_name, phone, message)
  values ('new.student@test.local', 'New Student', '+92-300-0000000', 'Please activate');
  raise notice 'PASS: anon submits pending access request';

  begin
    insert into public.access_requests (email, full_name)
    values ('NEW.STUDENT@test.local', 'Duplicate');
    raise exception 'FAIL: duplicate pending email accepted';
  exception when unique_violation then
    raise notice 'PASS: duplicate pending email denied (case-insensitive)';
  end;

  begin
    insert into public.access_requests (email, full_name, status)
    values ('pre.approved@test.local', 'Sneaky', 'approved');
    raise exception 'FAIL: anon inserted pre-approved request';
  exception when insufficient_privilege then
    raise notice 'PASS: anon pre-approved insert denied';
  end;

  begin
    insert into public.access_requests (email, full_name)
    values ('not-an-email', 'Bad Email');
    raise exception 'FAIL: invalid email accepted';
  exception when check_violation then
    raise notice 'PASS: invalid email format denied';
  end;

  begin
    perform count(*) from public.access_requests;
    raise exception 'FAIL: anon read access_requests';
  exception when insufficient_privilege then
    raise notice 'PASS: anon cannot read access requests';
  end;
end;
$$;
reset role;

-- Second request, to exercise the rejection path as admin below.
insert into public.access_requests (email, full_name)
values ('reject.me@test.local', 'Reject Me');

-- Student and instructor: no visibility into access requests.
set role authenticated;
set request.jwt.claim.sub = '33333333-3333-3333-3333-333333333333';
do $$
declare n integer;
begin
  select count(*) into n from public.access_requests;
  if n <> 0 then raise exception 'FAIL: student sees % access requests', n; end if;
  raise notice 'PASS: student cannot read access requests';

  update public.access_requests set status = 'approved'
    where email = 'new.student@test.local';
  get diagnostics n = row_count;
  if n <> 0 then raise exception 'FAIL: student reviewed a request'; end if;
  raise notice 'PASS: student cannot review access requests';
end;
$$;
set request.jwt.claim.sub = '22222222-2222-2222-2222-222222222222';
do $$
declare n integer;
begin
  select count(*) into n from public.access_requests;
  if n <> 0 then raise exception 'FAIL: instructor sees % access requests', n; end if;
  raise notice 'PASS: instructor cannot read access requests';
end;
$$;
reset role;

-- Academy admin: reads, approves (linking the created student profile),
-- rejects, and cannot review twice.
set role authenticated;
set request.jwt.claim.sub = '11111111-1111-1111-1111-111111111111';
do $$
declare n integer;
begin
  select count(*) into n from public.access_requests where status = 'pending';
  if n <> 2 then raise exception 'FAIL: admin sees % pending requests, expected 2', n; end if;
  raise notice 'PASS: admin reads pending access requests';

  begin
    update public.access_requests set status = 'approved'
      where email = 'new.student@test.local';
    raise exception 'FAIL: approval without approved_profile_id accepted';
  exception when insufficient_privilege then
    raise notice 'PASS: approval requires approved_profile_id';
  end;

  update public.access_requests
     set status = 'approved',
         approved_profile_id = '44444444-4444-4444-4444-444444444444'
   where email = 'new.student@test.local';
  get diagnostics n = row_count;
  if n <> 1 then raise exception 'FAIL: admin could not approve request'; end if;
  if (select reviewed_by from public.access_requests
       where email = 'new.student@test.local')
     <> '11111111-1111-1111-1111-111111111111' then
    raise exception 'FAIL: reviewed_by not set to reviewing admin';
  end if;
  if (select reviewed_at from public.access_requests
       where email = 'new.student@test.local') is null then
    raise exception 'FAIL: reviewed_at not set on approval';
  end if;
  raise notice 'PASS: admin approves request with reviewer + timestamp recorded';

  begin
    update public.access_requests set status = 'rejected'
      where email = 'new.student@test.local';
    raise exception 'FAIL: double review accepted';
  exception when insufficient_privilege then
    raise notice 'PASS: double review denied';
  end;

  update public.access_requests set status = 'rejected'
   where email = 'reject.me@test.local';
  get diagnostics n = row_count;
  if n <> 1 then raise exception 'FAIL: admin could not reject request'; end if;
  raise notice 'PASS: admin rejects request';

  select count(*) into n from public.audit_log
   where entity = 'access_request'
     and action in ('access_request.approved', 'access_request.rejected');
  if n <> 2 then raise exception 'FAIL: expected 2 review audit entries, got %', n; end if;
  raise notice 'PASS: review decisions written to audit log';
end;
$$;
reset role;

-- After rejection the same email may apply again (partial unique index).
set role anon;
set request.jwt.claim.sub = '';
do $$
begin
  insert into public.access_requests (email, full_name)
  values ('reject.me@test.local', 'Reject Me Again');
  raise notice 'PASS: email may re-apply after rejection';
end;
$$;
reset role;

do $$ begin raise notice 'ALL RLS ASSERTIONS PASSED'; end; $$;
