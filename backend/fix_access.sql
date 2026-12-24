-- Lets the game read the shop items and featured servers.
-- Row level security still decides which rows (only active items) can be seen.
grant usage on schema public to anon, authenticated;
grant select on public.store_items to anon, authenticated;
grant select on public.featured_servers to anon, authenticated;
