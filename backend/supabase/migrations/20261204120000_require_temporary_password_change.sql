-- App metadata is admin-controlled. Read the live auth row rather than stale JWT claims.
create or replace function private.password_ready() returns boolean
language sql stable security definer set search_path = '' as $$
select exists (select 1 from auth.users where id = auth.uid()
  and coalesce((raw_app_meta_data->>'must_change_password')::boolean, false) = false);
$$;
revoke all on function private.password_ready() from public;
grant execute on function private.password_ready() to authenticated;
create policy password_ready_gate on public.people as restrictive for all to authenticated using (private.password_ready()) with check (private.password_ready());
create policy password_ready_gate on public.loan_entries as restrictive for all to authenticated using (private.password_ready()) with check (private.password_ready());
create policy password_ready_gate on public.cash_entries as restrictive for all to authenticated using (private.password_ready()) with check (private.password_ready());
create policy password_ready_gate on public.notes as restrictive for all to authenticated using (private.password_ready()) with check (private.password_ready());
create policy password_ready_gate on public.profiles as restrictive for all to authenticated using (private.password_ready()) with check (private.password_ready());
create policy password_ready_gate on public.account_events as restrictive for all to authenticated using (private.password_ready()) with check (private.password_ready());
