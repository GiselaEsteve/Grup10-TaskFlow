# TaskFlow · AA1.2 — Fita F2
**Equip:** Gisela Esteve i Emma Rosendo · ENTI-UB

Basant-se en `TaskFlow_AA1.2_Codi(2).zip`, F2 integra autenticació local, comptes, projectes, tasques, comentaris i permisos. F3 incorporarà documents i l'escriptura del registre intern; F4 completarà el control criptogràfic i proves. F1 està integrada a develop; la validació real a Kali es conserva a `evidencies/f1-validacio-kali-2026-12-18.md`.

## Entorn
Kali Linux, Visual Studio Code, Git, Java 25, Maven 3.9.x, Node.js 24, npm, Docker Compose, OpenSSL, Python 3 i curl. Versions del projecte: Spring Boot 4.1.1, React 19.3.0, Vite 8.4.4, PostgreSQL 18.6. Entorn verificat a F1; la funcionalitat F2 resta pendent de validació.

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

## Integració prevista F2
La versió final de la fita inclourà el contracte de l'API i comprovacions HTTP amb registres ficticis. No confondre codi versionat amb resultats de proves executades. La revisió i execució a Kali resten pendents.

## Comprovacions F2
Amb l'API i la base de dades actives:
```bash
set -a; source .env; set +a
python3 scripts/proves-f2.py
python3 scripts/proves-tdd-http.py
(cd backend && mvn test)
```
Les proves creen projectes ficticis nous, comproven els permisos i l'estat i desactiven/reactiven un compte fictici de proves. Executar només en un entorn de laboratori amb dades fictícies. Vegeu docs/tdd-f2.md per a les comprovacions Red i Green sobre els commits corresponents.

## Recorreguts a capturar
- Admin: desactivar i reactivar membre2.
- Gestora: crear projecte, afegir membre i assignar tasca amb termini.
- Membre: passar a En procés, publicar comentari i enviar a En revisió.
- Gestora: completar tasca; comprovar que persisteix després de recarregar.
- Casos rebutjats: usuari sense sessió, perfil incorrecte i membre extern al projecte.
