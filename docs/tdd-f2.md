# TF-13 — Primer cicle TDD (contracte HTTP)
Data: 18/12/2026. Funcionalitat: diferenciar la manca d'identitat (401) d'un error CSRF o permís (403) en les mutacions protegides. El candidat del ZIP comprovava CSRF abans de la identitat.

## Resultats reals a Kali Linux
| Fase | Commit executat | Resultat observat |
|---|---|---|
| Red | `dd8e5ed10237531fb341bad4b34d9c528aa81e05` | HTTP 403, esperat 401; AssertionError. Prova fallida tal com es preveia. |
| Green | `875197f1a281e66fbe1e0386e2c4c027f96a5826` | HTTP 401, esperat 401; sense AssertionError. |

Mateixa prova a les dues fases: `python3 scripts/proves-tdd-http.py`. PostgreSQL de laboratori i Spring Boot executats a Kali. S'ha comprovat el HEAD abans de cada prova.

**Red (transcripció de la captura):**
```text
dd8e5ed
PATCH /api/accounts/1 sense sessió: HTTP 403; esperat 401
AssertionError: Contracte d'autenticació: esperat 401, obtingut 403
```

**Green (transcripció de la captura):**
```text
875197f
PATCH /api/accounts/1 sense sessió: HTTP 401; esperat 401
```

Les captures originals s'han facilitat al xat; aquestes transcripcions no són logs automàtics. PR #35.

## Refactor
Després de Green, revisió de les duplicacions: s'extreu `protectedActor(r)` per centralitzar l'ordre identitat → CSRF en les set mutacions protegides. Login continua exigint CSRF sense sessió autenticada prèvia. No es canvien les regles de rol, accés a recursos ni les consultes SQL. Validat en execució a Kali amb el commit `aa38767`.

## Regressió real — 18/12/2026
Executat a Kali sobre el commit `aa38767e9a2041c7fcacb3219ee4af59a402f6f5`:

- `python3 scripts/proves-tdd-http.py`: HTTP 401, esperat 401, sense error.
- `python3 scripts/proves-f2.py`: `Proves HTTP completades`, sense excepcions.
- `mvn -B -f backend/pom.xml test`: `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0`; `BUILD SUCCESS`.

Resultats observats a les captures facilitades per Gisela. La regressió s'ha superat; revisió humana pendent.
