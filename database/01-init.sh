#!/bin/bash
set -eu
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres \
  -v app_pw="$APP_DB_PASSWORD" -v audit_pw="$AUDIT_DB_PASSWORD" <<'SQL'
CREATE ROLE taskflow_app_user LOGIN PASSWORD :'app_pw';
CREATE ROLE taskflow_audit_user LOGIN PASSWORD :'audit_pw';
CREATE DATABASE taskflow_app;
CREATE DATABASE taskflow_audit;
REVOKE CONNECT ON DATABASE taskflow_app FROM PUBLIC;
REVOKE CONNECT ON DATABASE taskflow_audit FROM PUBLIC;
GRANT CONNECT ON DATABASE taskflow_app TO taskflow_app_user;
GRANT CONNECT ON DATABASE taskflow_audit TO taskflow_audit_user;
SQL
psql -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d taskflow_app -f /docker-entrypoint-initdb.d/schema/app.sql
psql -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d taskflow_audit -f /docker-entrypoint-initdb.d/schema/audit.sql
