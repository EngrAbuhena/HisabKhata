-- Cover existing RPCs that authorize through the shared active-account helper.
create or replace function private.is_active() returns boolean
language sql stable security definer set search_path = '' as $$
select coalesce((select p.status = 'active' from public.profiles p where p.user_id = auth.uid()), false)
 and private.password_ready();
$$;
