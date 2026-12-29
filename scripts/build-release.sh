#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

case "${1:-}" in
  "") output=build ;;
  --verify) output=build/reproduccio ;;
  *) echo "Ús: bash scripts/build-release.sh [--verify]" >&2; exit 2 ;;
esac
[[ $# -le 1 ]] || exit 2
if [[ -n "$(git status --porcelain)" ]]; then
  echo "El repositori ha d'estar net abans de construir." >&2
  exit 1
fi
source_sha=$(git rev-parse HEAD)
printf 'Commit font: %s\n' "$source_sha"
java -version
mvn -version
node -v
npm -v

(cd frontend && npm ci && npm audit && npm run build)
mvn -B -f backend/pom.xml clean package

mkdir -p "$output"
stage=$(mktemp -d "$output/.build-release.XXXXXX")
trap 'rm -rf -- "$stage"' EXIT

jar_name=taskflow-1.0.0-aa1.2.jar
cp "backend/target/$jar_name" "$stage/"
tar -czf "$stage/frontend.tar.gz" -C frontend/dist .
jar tf "$stage/$jar_name" > "$stage/jar-entries.txt"
grep -Fx 'BOOT-INF/classes/static/index.html' "$stage/jar-entries.txt"
printf '%s\n' "$source_sha" > "$stage/BUILD_SOURCE.txt"
(
  cd "$stage"
  sha256sum "$jar_name" frontend.tar.gz BUILD_SOURCE.txt > SHA256SUMS
  sha256sum -c SHA256SUMS
)
for file in "$jar_name" frontend.tar.gz BUILD_SOURCE.txt SHA256SUMS; do
  mv -- "$stage/$file" "$output/$file"
done
printf 'Artefactes: %s\n' "$output"
ls -lh "$output/$jar_name" "$output/frontend.tar.gz" "$output/BUILD_SOURCE.txt" "$output/SHA256SUMS"
