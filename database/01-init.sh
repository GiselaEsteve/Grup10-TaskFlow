#!/bin/bash
set -euo pipefail
# Inicialització exclusiva d'un clúster nou; no és una migració.
: "${POSTGRES_USER:?}" "${APP_DB_PASSWORD:?}" "${AUDIT_DB_PASSWORD:?}"
if [[ "$APP_DB_PASSWORD" == "$AUDIT_DB_PASSWORD" ]]; then echo 'Les credencials han de ser diferents' >&2; exit 1; fi
export APP_DB_PASSWORD AUDIT_DB_PASSWORD
base=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
psql -X -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d postgres <<'SQL'
DO $$ BEGIN
 IF EXISTS (SELECT FROM pg_database WHERE datname IN ('taskflow_app','taskflow_audit')) OR EXISTS (SELECT FROM pg_roles WHERE rolname IN ('taskflow_app_user','taskflow_audit_user')) THEN
 RAISE EXCEPTION 'Objectes TaskFlow existents: inicialització cancel·lada'; END IF;
END $$;
\getenv app_pw APP_DB_PASSWORD
\getenv audit_pw AUDIT_DB_PASSWORD
CREATE ROLE taskflow_app_user LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION NOBYPASSRLS PASSWORD :'app_pw';
CREATE ROLE taskflow_audit_user LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION NOBYPASSRLS PASSWORD :'audit_pw';
CREATE DATABASE taskflow_app;
CREATE DATABASE taskflow_audit;
REVOKE ALL ON DATABASE taskflow_app FROM PUBLIC;
REVOKE ALL ON DATABASE taskflow_audit FROM PUBLIC;
GRANT CONNECT ON DATABASE taskflow_app TO taskflow_app_user;
GRANT CONNECT ON DATABASE taskflow_audit TO taskflow_audit_user;
SQL
psql -X -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d taskflow_app -f "$base/schema/app.sql"
psql -X -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d taskflow_audit -f "$base/schema/audit.sql"
