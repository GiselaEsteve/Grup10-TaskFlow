# Validació F1 a Kali — 18/12/2026

**Entorn:** Kali Linux, VS Code, Java 25.0.5.1, Maven 3.9.16, Node 24.22.2, npm 12.2.2, Docker Compose 2.40.3-3. Versió de referència: develop després de les PR #31, #34, #32 i #33 (commit `188d94a7ab5cbd5b2aa682104b6cbe533c3201e2`). Les quatre PR han estat aprovades per `erosnij` abans de fusionar-se.

## Resultats observats a les captures facilitades

| Comprovació | Resultat real |
|---|---|
| `docker compose up -d db` | PostgreSQL 18.6 en execució, port local 5433 |
| Llistat de bases | taskflow_app i taskflow_audit presents |
| Taules | accounts, comments, files, project_members, projects, tasks; audit_events a la base interna |
| Backend | Spring Boot 4.1.1 arrencat al port 3001, compilació sense errors |
| Frontend | Vite 8.0.0 disponible a localhost:5173 |
| Interfície React | Mostra l'usuari fictici membre recuperat de PostgreSQL via API |
| `bash scripts/proves-f1.sh` | Correcte: connexió creuada rebutjada per permisos, escriptura de prova al registre amb ROLLBACK, resposta API `{'username': 'membre'}` |
| `npm audit` | 1 dependència amb severitat crítica (Vite 8.0.0–8.1.6 segons el report); npm proposa Vite 8.4.4 |

Hora mostrada a la prova: 2026-12-18T11:08:30-05:00. Les captures originals s'han facilitat al xat durant l'execució. Aquesta taula és una transcripció dels resultats visibles, no una captura ni un log generat automàticament.

## Seguiment de seguretat

Corregir la dependència Vite en una branca separada, tornar a executar `npm audit`, verificar la build i el circuit F1. No exposar el servidor de desenvolupament a la xarxa. La correcció queda pendent d'execució i verificació; no s'ha declarat resolta.

## Ús de la IA

ChatGPT ha guiat les comprovacions i ha redactat aquest registre a partir de les captures reals; l'execució a Kali l'ha fet l'usuària. No s'ha modificat `docs/decisions.md`.
