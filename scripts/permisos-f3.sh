#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
docker compose exec -T db psql -U postgres -d taskflow_app -v ON_ERROR_STOP=1 -f /docker-entrypoint-initdb.d/schema/permisos-app.sql
docker compose exec -T db psql -U postgres -d taskflow_app -v ON_ERROR_STOP=1 <<'SQL'
DO $$
BEGIN
 IF NOT has_column_privilege('taskflow_app_user','accounts','active','UPDATE') OR
    NOT has_column_privilege('taskflow_app_user','tasks','status','UPDATE') OR
    NOT has_table_privilege('taskflow_app_user','files','DELETE') OR
    has_column_privilege('taskflow_app_user','accounts','role','UPDATE') OR
    has_column_privilege('taskflow_app_user','tasks','title','UPDATE') OR
    has_table_privilege('taskflow_app_user','comments','UPDATE') OR
    has_table_privilege('taskflow_app_user','tasks','DELETE') OR
    has_database_privilege('taskflow_app_user','taskflow_audit','CONNECT') OR
    has_database_privilege('taskflow_audit_user','taskflow_app','CONNECT')
 THEN RAISE EXCEPTION 'Permisos incorrectes'; END IF;
END $$;
SQL
docker compose exec -T db psql -U postgres -d taskflow_audit -v ON_ERROR_STOP=1 <<'SQL'
DO $$
BEGIN
 IF NOT has_table_privilege('taskflow_audit_user','audit_events','INSERT') OR
    has_table_privilege('taskflow_audit_user','audit_events','SELECT') OR
    has_table_privilege('taskflow_audit_user','audit_events','UPDATE') OR
    has_table_privilege('taskflow_audit_user','audit_events','DELETE')
 THEN RAISE EXCEPTION 'Permisos auditoria incorrectes'; END IF;
END $$;
SQL
echo 'Permisos SQL verificats (operacions positives i negatives representatives).'
