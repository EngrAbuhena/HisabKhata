-- Allow newlines (\n, \r) and tabs (\t) in note bodies while still blocking
-- other ASCII control characters.
alter table public.notes drop constraint if exists notes_body_check;
alter table public.notes add constraint notes_body_check check (
    char_length(body) <= 100000
    and body !~ '[\x00-\x08\x0B\x0C\x0E-\x1F\x7F]'
);
