-- Testing is over: remove the fictional entries and keep collection closed until the owner opens it.
delete from public.submissions where is_test;
update public.intake_settings set mode = 'closed';
