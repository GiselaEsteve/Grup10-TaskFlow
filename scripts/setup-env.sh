#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [[ -e .env ]];then echo ".env ja existeix; no es modifica.";exit 0;fi
umask 077
{
 for name in POSTGRES_PASSWORD APP_DB_PASSWORD AUDIT_DB_PASSWORD TASKFLOW_HMAC_KEY;do printf '%s=%s\n' "$name" "$(openssl rand -hex 32)";done
 printf 'TASKFLOW_DEMO_PASSWORD=%s\n' "$(openssl rand -hex 16)"
} > .env
echo "Fitxer .env creat. Consulta la contrasenya fictícia localment, no la publiquis."
