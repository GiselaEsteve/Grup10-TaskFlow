#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
set -a; source .env; set +a
echo "Data: $(date -Iseconds)"
docker compose ps
docker compose exec -T db psql -U postgres -d postgres -v ON_ERROR_STOP=1 -Atc "SELECT datname FROM pg_database WHERE datname IN ('taskflow_app','taskflow_audit') ORDER BY 1"
docker compose exec -T -e PGPASSWORD="$APP_DB_PASSWORD" db psql -h localhost -U taskflow_app_user -d taskflow_app -v ON_ERROR_STOP=1 -Atc "SELECT username FROM accounts WHERE username='membre'"
cross=$(docker compose exec -T -e LC_ALL=C -e PGPASSWORD="$APP_DB_PASSWORD" db psql -h localhost -U taskflow_app_user -d taskflow_audit -c "SELECT 1" 2>&1) && { echo 'ERROR: connexió creuada permesa'; exit 1; }
printf '%s\n' "$cross" | grep -q 'permission denied for database' || { echo 'ERROR: causa de denegació no verificada'; exit 1; }
echo 'Connexió creuada rebutjada per permisos'
docker compose exec -T -e PGPASSWORD="$AUDIT_DB_PASSWORD" db psql -h localhost -U taskflow_audit_user -d taskflow_audit -v ON_ERROR_STOP=1 -c "BEGIN; INSERT INTO audit_events(action,result,request_id) VALUES('F1_TEST','SUCCESS','00000000-0000-0000-0000-000000000001'); ROLLBACK;"

curl -fsS http://127.0.0.1:3001/api/demo | python3 -c 'import json,sys; d=json.load(sys.stdin); assert d=={"username":"membre"},d; print(d)'
echo "Comprovació del circuit API–SQL completada; falta captura React."
