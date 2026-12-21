# TF-24 — Persistència en Linux local (21/12/2026)

Prova en dues fases, sense esborrar dades ni canviar claus. Només dades fictícies. La fase prepara crea un projecte únic, membre, tasca, comentari, document conservat i document eliminat, i verifica els dos registres d'auditoria corresponents. Desa una fixture local a `build/persistencia-f4.json` (ignorada per Git, sense secrets). La fase verifica obre noves sessions i compara els mateixos recursos i els mateixos registres, amb els bytes exactes i la descàrrega protegida per HMAC. Es conserva la fixture per revisar-la visualment.

1. Amb backend i PostgreSQL actius, carregar .env i executar `python3 scripts/proves-persistencia-f4.py prepara`.
2. Aturar backend amb Ctrl+C; executar `docker compose restart db`, esperar que `docker compose exec db pg_isready -U postgres` indiqui accepting connections, arrancar backend amb `bash scripts/run-backend.sh`. No usar down -v ni regenerar .env.
3. Amb backend actiu, carregar .env i executar `python3 scripts/proves-persistencia-f4.py verifica`.

Resultats esperats: APP correcte, fitxer HTTP 200 amb bytes exactes, auditoria amb els mateixos IDs, UUID, dates, actor i recurs; missatge PERSISTENCIA F4. Cal evidència del reinici real i les dues fases. Sintaxi Python comprovada; execució real pendent. Les regressions funcionals/defensives de TF-24 ja consten a `docs/tdd-f4.md` (`a372d8b`); persistència no acreditada fins a aquesta execució. No es prova restauració de backup ni fallada abrupta.


## Resultats observats — 21/12/2026

Tres captures de Kali de Gisela al commit `811bed3`: fase prepara, projecte/tasca 11, HTTP 201 en creacions i HTTP 200 en estat/eliminació, APP i document originals correctes, dos esdeveniments d'auditoria identificats, missatge PREPARAT. Fase verifica: noves sessions, consultes HTTP 200, projecte/pertinença/tasca/termini/estat/comentari/metadades correctes, descàrrega HTTP 200 amb bytes exactes i eliminació anterior conservada, els mateixos dos esdeveniments amb IDs, dates, actor, recurs i UUID; missatge PERSISTENCIA F4. La captura de reinici de PostgreSQL/backend encara no s'ha aportat; es constata la conservació entre les dues execucions, no es afirma reinici independentment acreditat fins a la seva evidència. Fixture conservada per prova UI.


## Confirmació del reinici — 21/12/2026

Captura aportada: `docker compose restart db` indica contenidor Started i `pg_isready` accepting connections. Execució posterior de verifica amb SHA `56c13b9`: noves sessions HTTP 200, projecte 11 i tasca 11 conservats, metadades i bytes exactes, eliminació anterior conservada, els mateixos dos esdeveniments d'auditoria amb IDs, dates, actor, recurs i UUID; PERSISTENCIA F4. Queda acreditada la conservació després del reinici real del contenidor PostgreSQL. No s'ha aportat captura del log d'arrencada Spring Boot però l'API funciona després del reinici SQL. No és prova de recuperació de backup.
