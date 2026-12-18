BEGIN;
REVOKE ALL ON SCHEMA public FROM PUBLIC;
CREATE TABLE public.accounts (
 id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 username text UNIQUE NOT NULL CHECK (btrim(username) <> ''),
 password_hash text NOT NULL CHECK (btrim(password_hash) <> ''),
 role text NOT NULL CHECK (role IN ('ADMIN','MANAGER','MEMBER')),
 active boolean NOT NULL DEFAULT true
);
CREATE TABLE public.projects (
 id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 name text NOT NULL CHECK (btrim(name) <> ''),
 manager_id bigint NOT NULL REFERENCES public.accounts(id)
);
CREATE TABLE public.project_members (
 project_id bigint REFERENCES public.projects(id),
 account_id bigint REFERENCES public.accounts(id),
 PRIMARY KEY(project_id,account_id)
);
CREATE TABLE public.tasks (
 id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 project_id bigint REFERENCES public.projects(id),
 assignee_id bigint REFERENCES public.accounts(id),
 title text NOT NULL CHECK (btrim(title) <> ''),
 description text NOT NULL,
 deadline date,
 status text NOT NULL DEFAULT 'PENDENT' CHECK(status IN ('PENDENT','EN_PROCES','EN_REVISIO','COMPLETADA')),
 CONSTRAINT tasks_assignment_ck CHECK ((project_id IS NULL AND assignee_id IS NULL AND deadline IS NULL) OR (project_id IS NOT NULL AND assignee_id IS NOT NULL AND deadline IS NOT NULL)),
 CONSTRAINT tasks_member_project_fk FOREIGN KEY(project_id,assignee_id) REFERENCES public.project_members(project_id,account_id)
);
CREATE TABLE public.comments (
 id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 task_id bigint NOT NULL REFERENCES public.tasks(id),
 author_id bigint NOT NULL REFERENCES public.accounts(id),
 body text NOT NULL CHECK (btrim(body) <> ''),
 created_at timestamptz NOT NULL DEFAULT now()
);
CREATE TABLE public.files (
 id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 task_id bigint NOT NULL REFERENCES public.tasks(id),
 author_id bigint NOT NULL REFERENCES public.accounts(id),
 original_name text NOT NULL CHECK (btrim(original_name) <> ''),
 internal_name text UNIQUE NOT NULL CHECK (btrim(internal_name) <> ''),
 size_bytes bigint NOT NULL CHECK (size_bytes >= 0),
 media_type text NOT NULL CHECK (btrim(media_type) <> ''),
 integrity_tag text NOT NULL CHECK (btrim(integrity_tag) <> '')
);
GRANT USAGE ON SCHEMA public TO taskflow_app_user;
GRANT SELECT, INSERT, UPDATE ON public.accounts, public.projects, public.project_members, public.tasks, public.comments, public.files TO taskflow_app_user;
GRANT DELETE ON public.files TO taskflow_app_user;
COMMIT;
