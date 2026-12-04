create or replace function private.require_active() returns void language plpgsql
security definer set search_path = '' as $$
begin
 if auth.uid() is null then
  raise exception 'authentication required' using errcode = '28000';
 end if;
 if not private.is_active() then
  raise exception 'active account with completed password setup required' using errcode = '42501';
 end if;
end;
$$;
