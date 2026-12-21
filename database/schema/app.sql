REVOKE CREATE ON SCHEMA public FROM PUBLIC;
CREATE TABLE accounts(id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY, username text UNIQUE NOT NULL, password_hash text NOT NULL, role text NOT NULL CHECK(role IN ('ADMIN','MANAGER','MEMBER')), active boolean NOT NULL DEFAULT true);
CREATE TABLE projects(id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,name text NOT NULL, manager_id bigint NOT NULL REFERENCES accounts(id));
CREATE TABLE project_members(project_id bigint REFERENCES projects(id), account_id bigint REFERENCES accounts(id), PRIMARY KEY(project_id,account_id));
CREATE TABLE tasks(id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,project_id bigint NOT NULL REFERENCES projects(id),assignee_id bigint NOT NULL REFERENCES accounts(id),title text NOT NULL,description text NOT NULL,deadline date NOT NULL,status text NOT NULL DEFAULT 'PENDENT' CHECK(status IN ('PENDENT','EN_PROCES','EN_REVISIO','COMPLETADA')));
CREATE TABLE comments(id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,task_id bigint NOT NULL REFERENCES tasks(id),author_id bigint NOT NULL REFERENCES accounts(id),body text NOT NULL,created_at timestamptz NOT NULL DEFAULT now());
CREATE TABLE files(id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,task_id bigint NOT NULL REFERENCES tasks(id),author_id bigint NOT NULL REFERENCES accounts(id),original_name text NOT NULL,internal_name text UNIQUE NOT NULL,size_bytes bigint NOT NULL,media_type text NOT NULL,integrity_tag text NOT NULL);
\ir permisos-app.sql
