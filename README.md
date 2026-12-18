# TaskFlow · AA1.2 — Fita F1
**Equip:** Gisela Esteve i Emma Rosendo · ENTI-UB

Candidat inicial basat en el ZIP de referència. R01–R07 i recorreguts complets s'integraran a les fites següents. F1 mostra una dada fictícia de PostgreSQL a React mitjançant Spring Boot. L'endpoint `/api/demo` és temporal, només retorna l'usuari fictici fix i es retirarà a F2.

## Entorn
Kali Linux, Visual Studio Code, Git, Java 25, Maven 3.9.x, Node.js 24, npm, Docker Compose, OpenSSL, Python 3 i curl. Versions verificades a Kali: Spring Boot 4.1.1, React 19.3.0 (dependència fixada), Vite 8.4.4 després de corregir l'avís d'auditoria, PostgreSQL 18.6. Vegeu `evidencies/f1-validacio-kali-2026-12-18.md`.

## Preparació
Des de la terminal integrada de Visual Studio Code, en un clon net:
```bash
bash scripts/setup-env.sh
docker compose up -d db
docker compose ps
(cd frontend && npm ci)
```
No eliminar volums existents. No publicar `.env` ni credencials.

Terminal 1:
```bash
bash scripts/run-backend.sh
```
Terminal 2:
```bash
cd frontend
npm run dev
```
Obrir http://127.0.0.1:5173. L'API usa el port 3001; el proxy de Vite envia les peticions al servidor. React no accedeix directament a SQL.

## Comprovacions F1
Amb backend i PostgreSQL actius:
```bash
bash scripts/proves-f1.sh
```
Resultat esperat: les dues bases existeixen, es recupera el registre fictici `membre`, es denega la connexió creuada i l'API retorna `{"username":"membre"}`. Capturar també la pantalla React. No s'han d'incloure secrets en les evidències.

## Documentació
- `docs/abast-mvp.md`, `docs/tracabilitat.md`, `docs/model-dades.md`
- DFD originals i adaptats editables a `docs/`.
- `docs/us-ia.md` i `ESTAT_PROJECTE.md`.
- `docs/decisions.md`: exclusivament autoria humana.
