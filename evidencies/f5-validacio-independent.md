# F5 — Reproducció anticipada de TF-28 en clon net

**Data:** 30/12/2026. **Execució:** Gisela Esteve, Kali Linux, directori nou `~/taskflow-validacio-f5`. **Branca:** `release/1.0.0-aa1.2`. **Commit font realment verificat:** `fb4adfb393b2b413f496c2e6a7928ca4ec29a630` (merge de PR #46).

Aquesta reproducció és anticipada: s'ha executat abans de rebre els artefactes de TF-27 d'Emma. Demostra la reconstrucció i execució sobre un clon nou i un volum de laboratori nou, però no acredita encara la verificació dels artefactes distribuïts per Emma, la independència respecte de la seva màquina de construcció ni el commit de release definitiu. No s'ha publicat cap etiqueta ni versió final. Les proves preliminars del dia 29 sobre 948fe8b es conserven a [f5-validacio.md](f5-validacio.md).

## Procediment observat

1. Clon nou de la branca release, verificació de l'estat i versions; no s'han reutilitzat la configuració ni els fitxers del clon anterior. Es mantingueren intactes els contenidors aliens.
2. `bash scripts/setup-env.sh`, `docker compose up -d db`, `pg_isready` i consulta del catàleg SQL. Volum nou; dues bases disponibles.
3. `bash scripts/build-release.sh --verify`: reconstrucció a `build/reproduccio/`, npm audit/build i Maven clean package (12/12 proves). Els tres fitxers inclosos al manifest es verifiquen. No es declara reproducció binària byte a byte amb un paquet extern.
4. Execució del JAR reconstruït amb la configuració local, a 127.0.0.1:3001, sense servidor Vite. Consulta dels comptes ficticis inicialitzats.
5. Scripts `proves-f2.py`, `proves-f3.py`, `proves-tdd-http.py`, `proves-tdd-hmac.py`: regressió funcional, autorització, fitxers, auditoria i integritat amb resultats esperats.
6. `proves-persistencia-f4.py prepara`; aturada de backend, reinici de PostgreSQL conservant volum i .env, arrencada del JAR i `proves-persistencia-f4.py verifica`. Resultat correcte de les tres parts.
7. Reinici del backend per a la prova específica `proves-rs05.py`; límit de login i recuperació verificats.
8. Recorregut visual de gestora i descàrrega del TXT fictici conservat. Un primer login retorna un missatge genèric; el següent recorregut mostra sessió correcta. No s'ha verificat la causa exacta de la incidència ni s'ha canviat codi.
9. Comprovació final de l'arbre Git, commit i `sha256sum -c SHA256SUMS`.

## Captures originals (24)

| Captura | Resultat observat |
|---|---|
| [01-clon-net.webp](f5-independent-captures/01-clon-net.webp) | Clon net de release, `fb4adfb`, arbre Git net. |
| [02-entorn-ports.webp](f5-independent-captures/02-entorn-ports.webp) | Java 25.0.5.1, Maven 3.9.16, Node 24.22.2, npm 12.2.2 i Docker Compose 2.40.3-3; no es veuen els ports 3001/5433 ocupats; altres contenidors no es toquen. |
| [03-inicialitzacio-db.webp](f5-independent-captures/03-inicialitzacio-db.webp) | `setup-env.sh` crea .env local; xarxa, volum pgdata i contenidor PostgreSQL 18.6 nous. Primera consulta encara sense resposta. |
| [04-dues-bases.webp](f5-independent-captures/04-dues-bases.webp) | `pg_isready` accepta connexions; catàleg SQL mostra taskflow_app i taskflow_audit (2 files). |
| [05-build-frontend.webp](f5-independent-captures/05-build-frontend.webp) | Script `build-release.sh --verify` a fb4adfb, npm ci, audit 0 vulnerabilitats detectades, Vite 8.4.4 (389 ms). |
| [06-build-backend-hashes.webp](f5-independent-captures/06-build-backend-hashes.webp) | Maven 12/12, 0 fallades/errors/omissions, BUILD SUCCESS (13,777 s), index.html integrat i hashes OK. |
| [07-arrencada-jar.webp](f5-independent-captures/07-arrencada-jar.webp) | JAR reconstruït des de build/reproduccio; Spring Boot 4.1.1 i Tomcat 3001, sense Vite. |
| [08-login-jar.webp](f5-independent-captures/08-login-jar.webp) | Pantalla de login a 127.0.0.1:3001. |
| [09-comptes-ficticis.webp](f5-independent-captures/09-comptes-ficticis.webp) | admin/ADMIN, gestora/MANAGER, membre i membre2/MEMBER; quatre comptes actius. |
| [10-regressio-f2.webp](f5-independent-captures/10-regressio-f2.webp) | Proves HTTP F2 completades; autorització i transicions positives/negatives. |
| [11-regressio-f3-inici.webp](f5-independent-captures/11-regressio-f3-inici.webp) | Documents, permisos i validació: 201/200 legítims; 401/403/404, 400/413 esperats. |
| [12-regressio-f3-final.webp](f5-independent-captures/12-regressio-f3-final.webp) | Límits, eliminacions i auditoria LOGIN, TASK_STATUS i FILE_DELETE; proves F3 completades. |
| [13-tdd-http-hmac.webp](f5-independent-captures/13-tdd-http-hmac.webp) | 401 sense sessió; document original HTTP 200, alterat HTTP 409, restaurat HTTP 200, eliminat HTTP 200. |
| [14-persistencia-prepara.webp](f5-independent-captures/14-persistencia-prepara.webp) | Fixture 4: projecte, pertinença, tasca, comentari, metadades i fitxer correctes; dos esdeveniments d'auditoria. |
| [15-reinici-db.webp](f5-independent-captures/15-reinici-db.webp) | Reinici del mateix contenidor sense perdre el volum; PostgreSQL accepta connexions. |
| [16-reinici-jar.webp](f5-independent-captures/16-reinici-jar.webp) | Rearrencada del JAR després de reiniciar PostgreSQL. |
| [17-persistencia-verifica.webp](f5-independent-captures/17-persistencia-verifica.webp) | APP, AUDIT i FITXER verificats; bytes exactes i eliminació anterior, mateixos identificadors i metadades d'auditoria. |
| [18-reinici-rs05.webp](f5-independent-captures/18-reinici-rs05.webp) | Backend reiniciat abans de la prova de límit. |
| [19-rs05.webp](f5-independent-captures/19-rs05.webp) | 20 logins ficticis sense CSRF amb 403; petició 21 amb 429, Retry-After 30 s; altres peticions 200 i recuperació del límit. |
| [20-login-rebutjat.webp](f5-independent-captures/20-login-rebutjat.webp) | Incidència de login amb missatge genèric; contrasenya oculta. No se n'ha determinat la causa exacta. |
| [21-ui-gestora.webp](f5-independent-captures/21-ui-gestora.webp) | Sessió gestora correcta; quatre projectes ficticis, incloent-hi persistència. |
| [22-ui-tasca-document.webp](f5-independent-captures/22-ui-tasca-document.webp) | Tasca en procés, comentari i document persistencia.txt conservats. |
| [23-ui-descarrega.webp](f5-independent-captures/23-ui-descarrega.webp) | Descàrrega completada: persistencia(2).txt, 47 bytes. |
| [24-hashes-finals.webp](f5-independent-captures/24-hashes-finals.webp) | Commit fb4adfb, arbre Git net; BUILD_SOURCE amb SHA complet i validació SHA-256 dels tres fitxers OK; JAR 22 MB, frontend 72 KB. |

Les captures provenen de les execucions de Gisela. S'han recuperat del xat amb autorització i s'han organitzat sense modificar els bytes originals; no s'inclou el fitxer .env ni els seus valors, ni els artefactes locals, ni fitxers de dades. Els horaris visibles a la VM tenen desplaçament -05:00.

## Resultat i pendents

- Reproducció anticipada correcta sobre el commit indicat: compilació Vite, 12/12 Maven, dues bases noves, quatre comptes ficticis, regressions F2/F3, TDD HTTP/HMAC, persistència de negoci/auditoria/fitxer, RS05, UI i integritat dels artefactes locals.
- L'auditoria npm informa de 0 vulnerabilitats detectades en aquella execució; no és garantia absoluta de seguretat. RS05 comprova el límit local de login i recuperació, no una prova de càrrega distribuïda.
- TF-27: pendent build i artefactes candidats d'Emma.
- TF-28: quan la candidata definitiva estigui disponible, confirmar que la màquina de construcció d'Emma i la de verificació són diferents, fer un clon net del commit candidat, comprovar els hashes distribuïts, contrastar el commit font, executar-lo i repetir les comprovacions requerides sobre la versió definitiva. Documentar incidències i correccions si escau. No tancar TF-28 només amb aquesta reproducció anticipada.
- TF-29: pendent verificació definitiva, integracions i release. El document humà de F4 no s'ha editat amb IA en aquesta PR.
