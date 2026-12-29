# TaskFlow · AA1.2 — Preparació de release F5
**Equip:** Gisela Esteve i Emma Rosendo · ENTI-UB

TaskFlow és un portal React per gestionar projectes, tasques, comentaris i documents. F1–F4 tècniques i documentació d'IA integrades a `develop` (`85f2e9c`, PR #45). TF-25 tancada; TF-26 pendent del contrast individual i del document de decisions d'autoria humana. La branca `release/1.0.0-aa1.2` parteix d'aquest commit. Encara no és la release final.

## Entorn
Kali Linux, Visual Studio Code, Git, Java 25, Maven 3.9.x, Node.js 24, npm, Docker Compose, OpenSSL, Python 3 i curl. Versions del projecte: Spring Boot 4.1.1, React 19.3.0, Vite 8.4.4, PostgreSQL 18.6. Entorn i recorreguts F2 verificats a Kali; vegeu `evidencies/f2-revisio-2026-12-18.md`.

## Preparació
Des de la terminal integrada de Visual Studio Code:
```bash
bash scripts/setup-env.sh
docker compose up -d db
docker compose ps
docker compose exec db pg_isready -U postgres
(cd frontend && npm ci && npm audit && npm run build)
```
No eliminar volums amb dades. No publicar `.env` ni credencials. L'endpoint temporal de F1 s'ha retirat; les instruccions originals es conserven a `docs/f1-execucio.md`.

Terminal 1:
```bash
bash scripts/run-backend.sh
```
Terminal 2:
```bash
cd frontend
npm run dev
```
Obrir http://127.0.0.1:5173. L'API usa el port 3001. Comptes ficticis: admin, gestora, membre; membre2 només per a proves defensives. La contrasenya és TASKFLOW_DEMO_PASSWORD del fitxer local .env. Si una base existent té hashes diferents, recuperar la contrasenya local corresponent o utilitzar un entorn de proves net, sense destruir dades.

## Validació F2
Contracte REST, recorreguts HTTP, proves unitàries, TDD i recorreguts React verificats a Kali amb registres ficticis. Integrat a develop.

## Comprovacions F2
Amb l'API i la base de dades actives:
```bash
set -a; source .env; set +a
python3 scripts/proves-f2.py
python3 scripts/proves-tdd-http.py
(cd backend && mvn test)
```
Les proves creen projectes ficticis nous, comproven els permisos i l'estat i desactiven/reactiven un compte fictici de proves. Executar només en un entorn de laboratori amb dades fictícies. Vegeu docs/tdd-f2.md per a les comprovacions Red i Green sobre els commits corresponents.

## Recorreguts verificats
- Admin: desactivar i reactivar membre (UI); membre2 (API).
- Gestora: crear projecte, afegir membre i assignar tasca amb termini.
- Membre: passar a En procés, publicar comentari i enviar a En revisió.
- Gestora: completar tasca; comprovar que persisteix després de recarregar.
- Casos rebutjats: usuari sense sessió, perfil incorrecte i membre extern al projecte.

## Documents F3
PDF/TXT fins a 5 MiB i 10 per tasca (límit serialitzat en la instància local), emmagatzematge privat `storage/` amb noms UUID, permisos Linux 0700 directori i 0600 fitxer. No publicar fitxers reals. L'API comprova sessió, pertinença i CSRF en mutacions. Els fitxers de F3 amb `integrity_tag` igual a `PENDENT_F4` no estan autenticats; F4 els rebutja amb HTTP 409, sense signar-los retroactivament. Comprovacions HTTP, SQL, recorreguts React F3 (inclòs rebuig del TXT buit), npm audit (0 vulnerabilitats detectades) i build verificats a Kali; evidències a `evidencies/f3-revisio-2026-12-21.md`.

## Registre i permisos F3
En una base de laboratori existent, amb PostgreSQL actiu, executar `bash scripts/permisos-f3.sh` abans de les proves. No elimina dades. En un clon net, la inicialització aplica els mateixos permisos. Registre intern separat amb INSERT únicament; s'inclouen login fallit, canvi d'estat i eliminació. Les dues bases i el fitxer són recursos independents: no hi ha transacció distribuïda, de manera que una fallada posterior pot deixar una operació de negoci sense registre o un fitxer orfe; no s'afirma atomicitat.

## Proves F3 (execució real a Kali documentada)
Vegeu `docs/proves-f3.md`. Amb entorn de laboratori i backend actiu: `set -a; source .env; set +a; python3 scripts/proves-f3.py`. El script utilitza Docker Compose per comprovar les metadades i l'auditoria amb l'administrador SQL local, no amb un usuari de negoci. No inclou secrets a les sortides. Les proves creen dades fictícies. Proposta de control F4 a `docs/proposta-criptografia-f4.md`, confirmada per l'equip abans de preparar la implementació.

## Control criptogràfic F4 (validat a Kali)
Les noves pujades calculen HMAC-SHA-256 dels bytes amb Java JCA. La clau de 32 bytes en hexadecimal es genera amb `scripts/setup-env.sh` i roman a `.env` local; no es mostra ni es versiona. El backend comprova l'etiqueta abans de retornar els bytes. No és xifrat ni autentica metadades; si es perd o canvia la clau, les etiquetes existents deixen de validar-se. No cal reinicialitzar la base. Proves: `python3 scripts/proves-tdd-hmac.py` amb `.env` carregat i `mvn -B -f backend/pom.xml test`. Vegeu `docs/tdd-f4.md`: Red `ded1f9d`, Green `3ca44a8`, refactor i regressions `a372d8b`, vuit proves Maven correctes. Persistència verificada a `56c13b9` després de reiniciar PostgreSQL; revisió independent pendent.


## Disponibilitat local (RS05)
Límits compartits per procés de 300 peticions/10 s i 20 logins/30 s, HTTP 429 amb Retry-After. Són per a laboratori local, no protecció distribuïda, contra DDoS ni per usuari. Vegeu `docs/proves-rs05.md`: login HTTP 429 i recuperació, Maven 12/12 observats a Kali el 21/12/2026; regressió final `56c13b9` correcta.


## Verificació final F4
Al commit `56c13b9`, Kali: npm audit 0 vulnerabilitats detectades, Vite 8.4.4 build correcte, reinici PostgreSQL i persistència verificada, HMAC/HTTP TDD/F2/F3 correctes, Maven 12/12. Vegeu `evidencies/f4-validacio-2026-12-21.md`. PR #42 i #43 integrades a develop el 22/12; PR #45 aprovada i integrada el 29/12.


## Arquitectura i configuració reproduïble
React (port 5173 en desenvolupament) → API Spring Boot/JDBC (localhost:3001) → PostgreSQL (localhost:5433 al host, 5432 al contenidor). L'API separa les connexions de negoci i auditoria; els fitxers resideixen a storage/ privat. La lògica principal i les consultes són al controlador Api.java; Rules, DocumentIntegrity i RequestBudget aïllen controls específics. No és una separació completa en capes de servei i repositori.

En un clon net, Docker inicialitza taskflow_app i taskflow_audit i els rols amb database/01-init.sh i database/schema/*.sql. El backend crea els comptes ficticis inicials si no existeixen. Conservar .env (inclosa la clau HMAC), el volum pgdata i storage/ en reinicis. No executar docker compose down -v. Els passos de preparació i desenvolupament s'han exercitat a Kali; el clon net independent i el paquet final encara s'han de validar a F5.

## Regressió i persistència
Amb dades exclusivament fictícies, backend iniciat i des de l'arrel:
```bash
git rev-parse --short HEAD
set -a; source .env; set +a
python3 scripts/proves-tdd-hmac.py
python3 scripts/proves-tdd-http.py
python3 scripts/proves-f2.py
python3 scripts/proves-f3.py
mvn -B -f backend/pom.xml test
```
Per a TF-24, seguir [proves de persistència](docs/proves-persistencia-f4.md): executar la fase prepara una vegada, aturar backend, reiniciar PostgreSQL sense eliminar el volum, esperar pg_isready, arrancar backend i executar verifica sobre la mateixa fixture. RS05 es prova separat amb backend acabat d'arrancar: python3 scripts/proves-rs05.py. Les proves creen recursos ficticis; no executar contra dades reals.

## Documentació i lliurament
- [Abast i requisits](docs/abast-mvp.md), [DFD](docs/dfd/fluxos-dfd.md), [model de dades](docs/model-dades.md), [API REST](docs/api-contract.md).
- [Traçabilitat](docs/tracabilitat.md), [TDD F2](docs/tdd-f2.md), [TDD F4](docs/tdd-f4.md), [revisió MVP](docs/revisio-mvp-f4.md).
- [Riscos i limitacions](docs/riscos-pendents.md), [ús d'IA](docs/us-ia.md), [matriu d'avaluació](docs/rubrica-aa12.md), [estat](ESTAT_PROJECTE.md).
- [Evidència F4](evidencies/f4-validacio-2026-12-21.md): captures observades i registre textual; [captures F4 originals](evidencies/f4-captures/INDEX_CAPTURES.md) incorporades amb la PR #45.
- F5: branca release creada, build candidata i reproducció independent pendents, després etiqueta i publicació v1.0.0-aa1.2. F6: lliurament campus abans del 04/01/2027 23:59. No s'ha publicat encara.


## Construcció i execució de la candidata F5

Amb Java 25, Maven 3.9.x, Node.js 24, npm, Git i eines Bash de Linux, des de l'arrel d'un clon net de la branca release, executar:
```bash
bash scripts/build-release.sh
(cd build && sha256sum -c SHA256SUMS)
```
El script requereix un arbre Git net, executa npm ci/audit/build i Maven clean package (inclou proves), comprova el frontend dins del JAR i genera només `build/taskflow-1.0.0-aa1.2.jar`, `build/frontend.tar.gz`, `build/BUILD_SOURCE.txt` i `build/SHA256SUMS`. BUILD_SOURCE identifica el commit font, previ al commit que afegeixi els artefactes. Els hashes comproven els fitxers concrets distribuïts; no es promet compilació idèntica byte a byte. Només s'afegeixen els quatre fitxers indicats; mai .env, storage, logs ni altres sortides.

Per a la verificació independent (TF-28), des d'una altra màquina/VM Linux i un clon net del commit candidat amb artefactes, comprovar els hashes distribuïts i reconstruir sense substituir-los:
```bash
git rev-parse HEAD
(cd build && sha256sum -c SHA256SUMS)
bash scripts/build-release.sh --verify
(cd build/reproduccio && sha256sum -c SHA256SUMS)
```
La reconstrucció es desa a `build/reproduccio/` (ignorat per Git). Preparar l'entorn i iniciar les bases:
```bash
bash scripts/setup-env.sh
docker compose up -d db
docker compose exec db pg_isready -U postgres
```
Esperar fins a «accepting connections» abans de continuar. En un clon net, verificar amb l'administrador local que `taskflow_app` i `taskflow_audit` existeixen:
```bash
docker compose exec db psql -U postgres -d postgres -c "SELECT datname FROM pg_database WHERE datname IN ('taskflow_app','taskflow_audit') ORDER BY datname;"
```
Des de l'arrel, executar el JAR distribuït (o el reconstruït a build/reproduccio per contrast, aturant el primer abans):
```bash
set -a; source .env; set +a
export TASKFLOW_FILES="$PWD/storage"
java -jar build/taskflow-1.0.0-aa1.2.jar
```
Obrir http://127.0.0.1:3001, sense servidor Vite, iniciar sessió amb els comptes ficticis i contrastar els recorreguts. Fer les proves HTTP, HMAC, persistència i RS05 dels apartats anteriors. No compartir contrasenyes ni claus. No usar dades reals, ni eliminar volums d'altres projectes. Si la màquina ja té serveis als ports 3001/5433, aturar-los de manera controlada abans d'iniciar el clon.

Evidències [preliminars F5](evidencies/f5-validacio.md): execució real al Kali existent de Gisela sobre `948fe8b`. No substitueix ni la construcció candidata d'Emma ni el clon independent de TF-28. La release i l'etiqueta només es publiquen després de completar TF-26, TF-27 i TF-28.
