# TaskFlow · AA1.2 — Fita F3
**Equip:** Gisela Esteve i Emma Rosendo · ENTI-UB

Basant-se en `TaskFlow_AA1.2_Codi(2).zip`, F2 integra autenticació local, comptes, projectes, tasques, comentaris i permisos. F3 incorpora documents i el registre intern (en PR successives); F4 completarà el control criptogràfic i proves. F1 està integrada a develop; la validació real a Kali es conserva a `evidencies/f1-validacio-kali-2026-12-18.md`.

## Entorn
Kali Linux, Visual Studio Code, Git, Java 25, Maven 3.9.x, Node.js 24, npm, Docker Compose, OpenSSL, Python 3 i curl. Versions del projecte: Spring Boot 4.1.1, React 19.3.0, Vite 8.4.4, PostgreSQL 18.6. Entorn i recorreguts F2 verificats a Kali; vegeu `evidencies/f2-revisio-2026-12-18.md`.

## Preparació
Des de la terminal integrada de Visual Studio Code:
```bash
bash scripts/setup-env.sh
docker compose up -d db
docker compose ps
(cd frontend && npm ci)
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
Contracte REST, recorreguts HTTP, proves unitàries, TDD i recorreguts React verificats a Kali amb registres ficticis. Revisió humana pendent.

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

## Control criptogràfic F4 (validat a Kali; revisió pendent)
Les noves pujades calculen HMAC-SHA-256 dels bytes amb Java JCA. La clau de 32 bytes en hexadecimal es genera amb `scripts/setup-env.sh` i roman a `.env` local; no es mostra ni es versiona. El backend comprova l'etiqueta abans de retornar els bytes. No és xifrat ni autentica metadades; si es perd o canvia la clau, les etiquetes existents deixen de validar-se. No cal reinicialitzar la base. Proves: `python3 scripts/proves-tdd-hmac.py` amb `.env` carregat i `mvn -B -f backend/pom.xml test`. Vegeu `docs/tdd-f4.md`: Red `ded1f9d`, Green `3ca44a8`, refactor i regressions `a372d8b`, vuit proves Maven correctes. Persistència verificada a `56c13b9` després de reiniciar PostgreSQL; revisió independent pendent.


## Disponibilitat local (RS05)
Límits compartits per procés de 300 peticions/10 s i 20 logins/30 s, HTTP 429 amb Retry-After. Són per a laboratori local, no protecció distribuïda, contra DDoS ni per usuari. Vegeu `docs/proves-rs05.md`: login HTTP 429 i recuperació, Maven 12/12 observats a Kali el 21/12/2026; regressió final `56c13b9` correcta.


## Verificació final F4
Al commit `56c13b9`, Kali: npm audit 0 vulnerabilitats detectades, Vite 8.4.4 build correcte, reinici PostgreSQL i persistència verificada, HMAC/HTTP TDD/F2/F3 correctes, Maven 12/12. Vegeu `evidencies/f4-validacio-2026-12-21.md`. PR #42 i #43 encara pendents de revisió/integració.
