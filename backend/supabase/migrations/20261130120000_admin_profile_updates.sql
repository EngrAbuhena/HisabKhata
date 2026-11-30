-- Allow SuperAdmin to update status and role (for non-superadmin accounts),
-- and Admin to enable/disable ordinary user accounts.
grant update (status, role) on public.profiles to authenticated;

create policy profiles_update_superadmin on public.profiles
    for update to authenticated
    using (private.is_superadmin() and role <> 'superadmin')
    with check (private.is_superadmin() and role in ('admin', 'user'));

create policy profiles_update_admin on public.profiles
    for update to authenticated
    using (private.has_admin_role() and role = 'user')
    with check (private.has_admin_role() and role = 'user');

create or replace function private.guard_profile_columns()
returns trigger
language plpgsql
set search_path = ''
as $$
declare
    v_authority boolean;
begin
    if new.user_id is distinct from old.user_id then
        raise exception 'profile ownership is immutable' using errcode = '42501';
    end if;

    v_authority := current_user = (
                       select pg_catalog.pg_get_userbyid(c.relowner)
                       from pg_catalog.pg_class c
                       where c.oid = 'public.profiles'::regclass
                   )
                   or coalesce((
                       select r.rolsuper from pg_catalog.pg_roles r
                       where r.rolname = current_user
                   ), false)
                   or current_user::text in ('service_role', 'supabase_admin', 'supabase_auth_admin')
                   or (private.is_superadmin() and old.role <> 'superadmin' and new.role in ('admin', 'user'))
                   or (private.has_admin_role() and old.role = 'user' and new.role = 'user');

    if not v_authority and (
           new.role is distinct from old.role
        or new.status is distinct from old.status
    ) then
        raise exception 'account role and status are server controlled'
            using errcode = '42501';
    end if;

    return new;
end;
$$;
