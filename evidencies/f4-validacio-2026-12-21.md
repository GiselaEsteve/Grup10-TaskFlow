# Evidència tècnica F4 — 21/12/2026

Responsable de l'execució: Gisela Esteve, Kali local i Visual Studio Code. Resultats observats a les captures aportades; no són execucions de l'assistent. Branca candidata `features/tf-23-24-mvp-persistencia`, SHA de l'última execució `56c13b9`.

| Evidència | Resultat real | Referència |
|---|---|---|
| TDD Red | HTTP 200 bytes alterats (esperat 409) | ded1f9d, docs/tdd-f4.md |
| TDD Green | HTTP 409, originals HTTP 200; Maven 8/8 | 3ca44a8 |
| Refactor | HMAC, TDD HTTP, F2/F3 i Maven 8/8 | a372d8b |
| UI descàrrega | 47 bytes, error d'integritat, descàrrega posterior 47 bytes | docs/revisio-mvp-f4.md |
| RS05 | 20 HTTP 403, 21a HTTP 429 Retry-After 30 s; recuperació, Maven 12/12 | docs/proves-rs05.md |
| npm audit | 0 vulnerabilitats detectades | 56c13b9 |
| npm run build | Vite 8.4.4, 15 mòduls, 658 ms, build correcte | 56c13b9 |
| Reinici DB | Contenidor Started, pg_isready accepting connections | 56c13b9 |
| Persistència | APP, AUDIT I FITXER VERIFICATS, mateixa fixture i dos esdeveniments | 56c13b9 |
| HMAC final | HTTP 200 originals, 409 alteració, 200 restauració, GREEN | 56c13b9 |
| TDD HTTP | PATCH sense sessió HTTP 401 esperat | 56c13b9 |
| F2 | Proves HTTP completades | 56c13b9 |
| F3 | Metadades, permisos, fitxers, límits i auditoria verificats | 56c13b9 |
| Maven final | RulesTest 3, DocumentIntegrityTest 5, RequestBudgetTest 4; 12, 0 fallades/errors/omissions, BUILD SUCCESS | 56c13b9 |

## Ordres de reexecució

```bash
cd frontend
npm audit
npm run build
cd ..
# Aturar el backend abans de reiniciar la base.
docker compose restart db
docker compose exec db pg_isready -U postgres
# Arrancar backend en una altra terminal: bash scripts/run-backend.sh
git rev-parse --short HEAD
set -a
source .env
set +a
python3 scripts/proves-persistencia-f4.py verifica
python3 scripts/proves-tdd-hmac.py
python3 scripts/proves-tdd-http.py
python3 scripts/proves-f2.py
python3 scripts/proves-f3.py
mvn -B -f backend/pom.xml test
```

La fase prepara de persistència s'executa una vegada abans del reinici; no es repeteix sobre la mateixa fixture. RS05 es prova separat amb backend acabat d'arrancar. No esborra volums, no regenera secrets.

## Pendents

Revisió independent d'Emma i merge de PR #42 i #43 (aquesta última s'ha de retargetar a develop després de #42), documentació final TF-25, rúbrica TF-26, reproducció i release F5. No s'ha provat saturació general HTTP, recuperació de backup ni desplegament públic HTTPS. Les captures originals no s'han afegit a la branca pública en aquest commit; el registre textual reflecteix les captures observades. No s'ha modificat el registre humà de decisions.
