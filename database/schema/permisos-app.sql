-- Permisos de negoci necessaris per al MVP en F3. Idempotent.
REVOKE ALL PRIVILEGES ON ALL TABLES IN SCHEMA public FROM taskflow_app_user;
REVOKE ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public FROM taskflow_app_user;
GRANT USAGE ON SCHEMA public TO taskflow_app_user;
GRANT SELECT, INSERT ON accounts, projects, project_members, tasks, comments, files TO taskflow_app_user;
GRANT UPDATE (active) ON accounts TO taskflow_app_user;
GRANT UPDATE (status) ON tasks TO taskflow_app_user;
GRANT DELETE ON files TO taskflow_app_user;
GRANT USAGE ON ALL SEQUENCES IN SCHEMA public TO taskflow_app_user;
