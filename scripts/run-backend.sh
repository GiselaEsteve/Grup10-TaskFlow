#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
set -a;source .env;set +a
export TASKFLOW_FILES="$(pwd)/storage"
cd backend
exec mvn spring-boot:run
