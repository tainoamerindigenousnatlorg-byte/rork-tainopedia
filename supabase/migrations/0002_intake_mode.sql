-- Lets the app say that collection is closed before anyone fills in a form. Reveals only the mode.
create function public.intake_mode() returns text
language sql stable security definer set search_path = '' as $$ select mode from public.intake_settings $$;
revoke all on function public.intake_mode() from public, anon, authenticated;
grant execute on function public.intake_mode() to anon, authenticated;

-- While the checks run, only entries marked [TEST] are accepted.
update public.intake_settings set mode = 'testing';
