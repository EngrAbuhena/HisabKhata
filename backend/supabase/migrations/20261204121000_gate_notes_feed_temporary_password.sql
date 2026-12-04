create or replace view public.notes_feed with (security_barrier = true) as
select n.id, n.client_id, n.title, n.body, n.is_public, n.show_author, n.pinned,
 n.created_at, n.updated_at, n.owner_id = auth.uid() as is_mine,
 case when p.role = 'superadmin'::public.account_role then null::text
 when n.is_public and n.show_author then coalesce(p.display_name, 'User'::text)
 else null::text end as author_display_name
from public.notes n join public.profiles p on p.user_id = n.owner_id
where private.is_active() and private.password_ready() and n.deleted_at is null
 and (n.owner_id = auth.uid() or n.is_public);
