-- TAINOPEDIA submissions. The app can only call submit_contribution(); every table is closed to visitors.

create table public.intake_settings (
  id boolean primary key default true check (id),
  -- closed: refuse all. testing: accept only titles or names starting with [TEST]. open: accept everyone.
  mode text not null default 'closed' check (mode in ('closed', 'testing', 'open')),
  salt text not null default gen_random_uuid()::text || gen_random_uuid()::text
);
insert into public.intake_settings default values;

create table public.submission_categories (
  code text primary key check (code ~ '^[a-z_]{3,30}$'),
  label_en text not null,
  label_es text not null,
  required text[] not null
);
insert into public.submission_categories (code, label_en, label_es, required) values
  ('listing', 'Suggest a listing', 'Sugerir una ficha', '{name,listing_category,description}'),
  ('organization', 'Organization or tribal community', 'Organización o comunidad tribal', '{name,country,description}'),
  ('site', 'Historical or cultural site', 'Sitio histórico o cultural', '{name,country,description}'),
  ('event', 'Event, Areíto or Indigenous gathering', 'Evento, Areíto o encuentro indígena', '{title,starts_on,country,description}'),
  ('healthcare', 'Healthcare provider', 'Proveedor de salud', '{name,classification,eligibility,services,country,sources}'),
  ('practitioner', 'Cultural practitioner', 'Practicante cultural', '{name,description}'),
  ('elder', 'Elder or knowledge keeper', 'Persona mayor o guardián del conocimiento', '{name,relationship,description}'),
  ('education', 'Educational institution or academic program', 'Institución educativa o programa académico', '{name,description}'),
  ('publication', 'Book or scholarly publication', 'Libro o publicación académica', '{title,description}'),
  ('language', 'Language or linguistic resource', 'Idioma o recurso lingüístico', '{title,description}'),
  ('correction', 'Request a correction', 'Solicitar una corrección', '{title,description}'),
  ('removal', 'Request removal of a listing', 'Solicitar la eliminación de una ficha', '{title,relationship,description}'),
  ('inaccurate', 'Report inaccurate information', 'Reportar información inexacta', '{title,description}'),
  ('inappropriate', 'Report inappropriate content', 'Reportar contenido inapropiado', '{title,description}'),
  ('general', 'General inquiry or feedback', 'Consulta general o comentarios', '{title,description}');

-- Filled only by the database owner. Sign-in (email and password) comes in a later phase.
create table public.platform_admins (
  user_id uuid primary key references auth.users (id) on delete cascade,
  role text not null default 'administrator' check (role in ('owner', 'administrator')),
  active boolean not null default true,
  created_at timestamptz not null default now()
);

-- Prepared for later: what one person may do inside one community, separate from platform administration.
create table public.community_permissions (
  user_id uuid not null references auth.users (id) on delete cascade,
  community_id text not null check (char_length(community_id) between 1 and 120),
  permission text not null check (char_length(permission) between 1 and 60),
  created_at timestamptz not null default now(),
  primary key (user_id, community_id, permission)
);

create table public.submissions (
  id uuid primary key default gen_random_uuid(),
  reference text not null unique,
  client_key uuid not null unique,
  fingerprint text not null,
  category text not null references public.submission_categories (code),
  related_id text check (char_length(related_id) <= 140),
  name text check (char_length(name) <= 160),
  title text not null check (char_length(title) between 1 and 160),
  description text check (char_length(description) <= 4000),
  country text check (char_length(country) <= 80),
  region text check (char_length(region) <= 80),
  city text check (char_length(city) <= 80),
  website text check (char_length(website) <= 300),
  phone text check (char_length(phone) <= 40),
  email text check (char_length(email) <= 160),
  social text[] not null default '{}' check (cardinality(social) <= 10),
  sources text[] not null default '{}' check (cardinality(sources) <= 10),
  details jsonb not null default '{}' check (jsonb_typeof(details) = 'object'),
  submitter_name text check (char_length(submitter_name) <= 120),
  submitter_email text check (char_length(submitter_email) <= 160),
  submitter_phone text check (char_length(submitter_phone) <= 40),
  language text not null check (language in ('en', 'es')),
  consent boolean not null check (consent),
  -- Hints for the reviewer that the text may hold protected information.
  sensitivity_flags text[] not null default '{}',
  is_test boolean not null default false,
  status text not null default 'pending_review' check (status in
    ('pending_review', 'under_review', 'info_requested', 'approved', 'rejected', 'duplicate', 'resolved', 'archived')),
  assigned_to uuid references public.platform_admins (user_id) on delete set null,
  admin_notes text check (char_length(admin_notes) <= 8000),
  decision_reason text check (char_length(decision_reason) <= 2000),
  reviewed_at timestamptz,
  resolved_at timestamptz,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
create index submissions_queue on public.submissions (status, created_at desc);
create index submissions_category on public.submissions (category, created_at desc);
create index submissions_related on public.submissions (related_id) where related_id is not null;
create index submissions_assigned on public.submissions (assigned_to) where assigned_to is not null;
create index submissions_fingerprint on public.submissions (fingerprint, created_at desc);

create table public.submission_history (
  id bigint generated always as identity primary key,
  submission_id uuid not null references public.submissions (id) on delete cascade,
  changed_by uuid,
  from_status text,
  to_status text not null,
  changed_fields text[] not null default '{}',
  reason text,
  created_at timestamptz not null default now()
);
create index submission_history_submission on public.submission_history (submission_id, created_at);

-- Counts recent tries. Holds a salted hash, never an internet address.
create table public.submission_attempts (
  id bigint generated always as identity primary key,
  visitor text not null,
  accepted boolean not null default false,
  created_at timestamptz not null default now()
);
create index submission_attempts_visitor on public.submission_attempts (visitor, created_at);
create index submission_attempts_created on public.submission_attempts (created_at);

-- Administrators must have signed in with a second factor (aal2).
create function public.is_platform_admin() returns boolean
language sql stable security definer set search_path = '' as $$
  select coalesce(auth.jwt() ->> 'aal', '') = 'aal2'
    and exists (select 1 from public.platform_admins a where a.user_id = auth.uid() and a.active)
$$;

create function public.submission_before_update() returns trigger
language plpgsql security definer set search_path = '' as $$
begin
  new.updated_at := now();
  if new.status is distinct from old.status then
    if new.status = 'rejected' and coalesce(btrim(new.decision_reason), '') = '' then
      raise exception 'A reason is required to reject a submission';
    end if;
    if new.status <> 'pending_review' then new.reviewed_at := coalesce(old.reviewed_at, now()); end if;
    new.resolved_at := case when new.status in ('approved', 'rejected', 'duplicate', 'resolved', 'archived') then coalesce(old.resolved_at, now()) end;
  end if;
  return new;
end $$;

create function public.submission_record_history() returns trigger
language plpgsql security definer set search_path = '' as $$
declare
  fields text[] := '{}';
begin
  if tg_op = 'UPDATE' then
    select coalesce(array_agg(n.key order by n.key), '{}') into fields
      from jsonb_each(to_jsonb(new)) n
      where n.value is distinct from (to_jsonb(old) -> n.key) and n.key <> 'updated_at';
    if cardinality(fields) = 0 then return null; end if;
    insert into public.submission_history (submission_id, changed_by, from_status, to_status, changed_fields, reason)
      values (new.id, auth.uid(), old.status, new.status, fields, new.decision_reason);
  else
    insert into public.submission_history (submission_id, changed_by, to_status) values (new.id, auth.uid(), new.status);
  end if;
  return null;
end $$;

create trigger submission_before_update before update on public.submissions
  for each row execute function public.submission_before_update();
create trigger submission_record_history after insert or update on public.submissions
  for each row execute function public.submission_record_history();

-- The only door for the public. Answers {ok, reference} or {ok: false, code, field}, never an internal error.
create function public.submit_contribution(payload jsonb) returns jsonb
language plpgsql security definer set search_path = '' as $$
declare
  limits constant jsonb := '{"title":160,"name":160,"description":4000,"country":80,"region":80,"city":80,"website":300,"phone":40,"email":160,"submitter_name":120,"submitter_email":160,"submitter_phone":40}';
  detail_limits constant jsonb := '{"listing_category":60,"address":300,"starts_on":10,"ends_on":10,"classification":40,"tribal_ownership":20,"native_ownership":20,"eligibility":20,"enrollment":20,"services":1500,"relationship":500,"program":160,"published":80}';
  options constant jsonb := '{"classification":["native_focused","tribal","native_specific","federal","native_owned","support","business","national"],"tribal_ownership":["yes","no","unknown"],"native_ownership":["yes","no","unknown"],"eligibility":["public","restricted","unknown"],"enrollment":["required","not_required","unknown"]}';
  settings public.intake_settings;
  kind public.submission_categories;
  headers jsonb;
  who text;
  attempt bigint;
  clean jsonb := '{}';
  extra jsonb := '{}';
  links jsonb := '{}';
  item record;
  entry jsonb;
  words text;
  everything text;
  print text;
  flags text[] := '{}';
  known text;
  code text;
begin
  select * into settings from public.intake_settings;
  if settings.mode = 'closed' then return '{"ok":false,"code":"closed"}'; end if;
  if payload is null or jsonb_typeof(payload) <> 'object' or char_length(payload::text) > 20000 then
    return '{"ok":false,"code":"invalid"}';
  end if;

  headers := coalesce(nullif(current_setting('request.headers', true), ''), '{}')::jsonb;
  who := encode(sha256(convert_to(settings.salt || coalesce(headers ->> 'cf-connecting-ip', nullif(btrim(split_part(headers ->> 'x-forwarded-for', ',', 1)), ''), 'unknown'), 'UTF8')), 'hex');
  perform pg_advisory_xact_lock(hashtext('visitor' || who));
  delete from public.submission_attempts where created_at < now() - interval '2 days';
  if (select count(*) from public.submission_attempts a where a.visitor = who and a.created_at > now() - interval '1 hour') >= 40 then
    return '{"ok":false,"code":"rate_limited"}';
  end if;
  insert into public.submission_attempts (visitor) values (who) returning id into attempt;

  -- A name this list does not hold, such as status or admin_notes, refuses the whole request.
  if exists (select 1 from jsonb_object_keys(payload) k where not (limits ? k) and k not in ('category', 'client_key', 'related_id', 'language', 'consent', 'social', 'sources', 'details')) then
    return '{"ok":false,"code":"invalid"}';
  end if;
  select * into kind from public.submission_categories c where c.code = payload ->> 'category';
  if kind.code is null then return '{"ok":false,"code":"invalid","field":"category"}'; end if;
  if coalesce(payload ->> 'client_key', '') !~ '^[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}$' then return '{"ok":false,"code":"invalid"}'; end if;
  if coalesce(payload ->> 'language', '') not in ('en', 'es') then return '{"ok":false,"code":"invalid","field":"language"}'; end if;
  if (payload -> 'consent') is distinct from 'true'::jsonb then return '{"ok":false,"code":"consent","field":"consent"}'; end if;
  if coalesce(payload ->> 'related_id', 'x') !~ '^\S{1,140}$' then return '{"ok":false,"code":"invalid"}'; end if;
  if jsonb_typeof(coalesce(payload -> 'details', '{}')) <> 'object' then return '{"ok":false,"code":"invalid"}'; end if;

  for item in
    select k.key, k.value, limits as rules, false as is_detail from jsonb_each(payload) k where limits ? k.key
    union all
    select k.key, k.value, detail_limits, true from jsonb_each(coalesce(payload -> 'details', '{}')) k
  loop
    if not (item.rules ? item.key) then return '{"ok":false,"code":"invalid"}'; end if;
    if item.value = 'null'::jsonb then continue; end if;
    if jsonb_typeof(item.value) <> 'string' then return jsonb_build_object('ok', false, 'code', 'invalid', 'field', item.key); end if;
    words := btrim(regexp_replace(item.value #>> '{}', '[\x01-\x08\x0b\x0c\x0e-\x1f]', '', 'g'), E' \t\r\n');
    if words = '' then continue; end if;
    if char_length(words) > (item.rules ->> item.key)::int then return jsonb_build_object('ok', false, 'code', 'too_long', 'field', item.key); end if;
    if (item.key = 'website' and words !~* '^https?://[^\s/]+\.[^\s]+$')
      or (item.key in ('email', 'submitter_email') and words !~ '^[^\s@,;]+@[^\s@,;]+\.[^\s@,;]{2,}$')
      or (item.key in ('phone', 'submitter_phone') and (words !~ '^[0-9 +().,/x-]+$' or char_length(regexp_replace(words, '\D', '', 'g')) < 7))
      or (options ? item.key and not (options -> item.key) ? words) then
      return jsonb_build_object('ok', false, 'code', 'invalid', 'field', item.key);
    end if;
    if item.key in ('starts_on', 'ends_on') then
      begin
        if words !~ '^\d{4}-\d{2}-\d{2}$' or words::date is null then raise invalid_datetime_format; end if;
      exception when data_exception then
        return jsonb_build_object('ok', false, 'code', 'invalid', 'field', item.key);
      end;
    end if;
    if item.is_detail then extra := extra || jsonb_build_object(item.key, words); else clean := clean || jsonb_build_object(item.key, words); end if;
  end loop;
  if (extra ->> 'ends_on')::date < (extra ->> 'starts_on')::date then return '{"ok":false,"code":"invalid","field":"ends_on"}'; end if;

  foreach known in array array['social', 'sources'] loop
    entry := coalesce(payload -> known, '[]');
    if jsonb_typeof(entry) <> 'array' or jsonb_array_length(entry) > 10
      or exists (select 1 from jsonb_array_elements(entry) e where jsonb_typeof(e) <> 'string' or char_length(e #>> '{}') > 300 or (e #>> '{}') !~* '^https?://[^\s/]+\.[^\s]+$') then
      return jsonb_build_object('ok', false, 'code', 'invalid', 'field', known);
    end if;
    links := links || jsonb_build_object(known, entry);
  end loop;

  foreach known in array kind.required loop
    if not (clean ? known) and not (extra ? known) and coalesce(jsonb_array_length(links -> known), 0) = 0 then
      return jsonb_build_object('ok', false, 'code', 'required', 'field', known);
    end if;
  end loop;

  everything := concat_ws(E'\n', clean ->> 'title', clean ->> 'name', clean ->> 'description', (select string_agg(d.value, E'\n') from jsonb_each_text(extra) d));
  -- Refused outright: social security numbers and exact map coordinates.
  if everything ~ '\m\d{3}-\d{2}-\d{4}\M' or everything ~ '-?\d{1,3}\.\d{3,}\s*[,;/ ]\s*-?\d{1,3}\.\d{3,}' or everything ~ '\d{1,3}\s*°\s*\d{1,2}' then
    return '{"ok":false,"code":"sensitive"}';
  end if;
  if (select count(*) from regexp_matches(everything, 'https?://', 'gi')) > 3 then return '{"ok":false,"code":"links","field":"description"}'; end if;
  select coalesce(array_agg(f.flag), '{}') into flags from (values
    ('ceremonial', '(secret|restricted|sacred) (ceremon|ritual|knowledge)|(ceremonia|ritual|conocimiento)s? (secret|restringid|sagrad)'),
    ('membership_records', 'enrollment (number|record)|tribal roll|membership record|registros? de membres'),
    ('dna', '\mdna (result|test|match)|\m(resultados?|pruebas?) de adn'),
    ('medical', 'diagnos|medical (record|history)|insurance (id|number)|historial m[eé]dico|n[uú]mero de seguro'),
    ('identity_documents', 'passport|social security|driver.?s licen[cs]e|pasaporte|seguro social|licencia de conducir'),
    ('minors', '\m(minor|child|years old|under 18)\M|\m(menor de edad|niñ[oa]|años de edad)\M'),
    ('contact_in_text', '[^\s@]+@[^\s@]+\.[a-z]{2,}|\(?\d{3}\)?[ .-]\d{3}[ .-]\d{4}')
  ) as f (flag, pattern) where everything ~* f.pattern;

  print := encode(sha256(convert_to(concat_ws('|', kind.code, coalesce(payload ->> 'related_id', ''), lower(regexp_replace(concat_ws('|', clean ->> 'title', clean ->> 'name', clean ->> 'description', extra::text), '\s+', ' ', 'g'))), 'UTF8')), 'hex');
  perform pg_advisory_xact_lock(hashtext('print' || print));
  -- The app sends the same key when it retries, so a lost answer never makes a second submission.
  select s.reference into code from public.submissions s where s.client_key = (payload ->> 'client_key')::uuid and s.fingerprint = print;
  if code is not null then return jsonb_build_object('ok', true, 'reference', code); end if;
  if exists (select 1 from public.submissions s where s.fingerprint = print and s.created_at > now() - interval '30 days') then
    return '{"ok":false,"code":"duplicate"}';
  end if;
  if settings.mode = 'testing' and coalesce(clean ->> 'title', clean ->> 'name') not like '[TEST]%' then return '{"ok":false,"code":"closed"}'; end if;
  if (select count(*) from public.submission_attempts a where a.visitor = who and a.accepted and a.created_at > now() - interval '10 minutes') >= 5
    or (select count(*) from public.submission_attempts a where a.visitor = who and a.accepted and a.created_at > now() - interval '1 day') >= 20
    or (select count(*) from public.submission_attempts a where a.accepted and a.created_at > now() - interval '1 day') >= 500 then
    return '{"ok":false,"code":"rate_limited"}';
  end if;

  code := upper(replace(gen_random_uuid()::text, '-', ''));
  code := 'TP-' || substr(code, 1, 5) || '-' || substr(code, 6, 5);
  insert into public.submissions (reference, client_key, fingerprint, category, related_id, name, title, description, country, region, city,
    website, phone, email, social, sources, details, submitter_name, submitter_email, submitter_phone, language, consent, sensitivity_flags, is_test)
  values (code, (payload ->> 'client_key')::uuid, print, kind.code, payload ->> 'related_id', clean ->> 'name', coalesce(clean ->> 'title', clean ->> 'name'),
    clean ->> 'description', clean ->> 'country', clean ->> 'region', clean ->> 'city', clean ->> 'website', clean ->> 'phone', clean ->> 'email',
    array(select jsonb_array_elements_text(links -> 'social')), array(select jsonb_array_elements_text(links -> 'sources')), extra,
    clean ->> 'submitter_name', clean ->> 'submitter_email', clean ->> 'submitter_phone', payload ->> 'language', true, flags, settings.mode = 'testing');
  update public.submission_attempts set accepted = true where id = attempt;
  return jsonb_build_object('ok', true, 'reference', code);
exception when others then
  raise log 'submit_contribution failed: %', sqlstate;
  return '{"ok":false,"code":"server"}';
end $$;

alter table public.intake_settings enable row level security;
alter table public.submission_categories enable row level security;
alter table public.platform_admins enable row level security;
alter table public.community_permissions enable row level security;
alter table public.submissions enable row level security;
alter table public.submission_history enable row level security;
alter table public.submission_attempts enable row level security;

revoke all on public.intake_settings, public.submission_categories, public.platform_admins, public.community_permissions,
  public.submissions, public.submission_history, public.submission_attempts from public, anon, authenticated;
revoke all on function public.is_platform_admin(), public.submission_before_update(), public.submission_record_history(),
  public.submit_contribution(jsonb) from public, anon, authenticated;
grant execute on function public.submit_contribution(jsonb) to anon, authenticated;
grant execute on function public.is_platform_admin() to authenticated;

-- What a signed-in administrator will use from the future dashboard. Nothing can be deleted or created by hand.
grant select on public.submissions, public.submission_history, public.submission_categories, public.platform_admins to authenticated;
grant update (category, related_id, name, title, description, country, region, city, website, phone, email, social, sources, details,
  status, assigned_to, admin_notes, decision_reason) on public.submissions to authenticated;
create policy "Administrators read submissions" on public.submissions for select to authenticated using ((select public.is_platform_admin()));
create policy "Administrators review submissions" on public.submissions for update to authenticated
  using ((select public.is_platform_admin())) with check ((select public.is_platform_admin()));
create policy "Administrators read history" on public.submission_history for select to authenticated using ((select public.is_platform_admin()));
create policy "Administrators read categories" on public.submission_categories for select to authenticated using ((select public.is_platform_admin()));
create policy "Administrators read administrators" on public.platform_admins for select to authenticated using ((select public.is_platform_admin()));
