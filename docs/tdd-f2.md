# TF-13 — Primer cicle TDD (contracte HTTP)
Data de preparació: 18/12/2026. Funcionalitat nova: diferenciar la manca d'identitat (401) d'un error CSRF o permís (403) en les mutacions protegides. El candidat del ZIP comprovava CSRF abans de la identitat.

1. Red: afegir `scripts/proves-tdd-http.py` abans de modificar el controlador. Amb API activa, executar `python3 scripts/proves-tdd-http.py`. Esperat per contracte: 401. El codi anterior prioritza CSRF i es preveu 403; **resultat real pendent**, no es declara Red executat.
2. Green: canviar l'ordre d'autorització en les mutacions protegides, mantenint el control CSRF després de validar la sessió. Login continua exigint CSRF. Repetir exactament la mateixa prova. **Resultat real pendent**.
3. Refactor: revisar duplicacions després d'executar Green; no es declara refactorització necessària o efectuada fins a la verificació.
4. Regressió: `python3 scripts/proves-f2.py` i `(cd backend && mvn test)`.

L'entorn actual no disposa de Java 25, Maven, Docker ni PostgreSQL. Es mantindran els commits ordenats per poder executar Red i Green a Kali i guardar la sortida amb data i SHA. No es fabrica cap historial de proves.

Commit Red (prova definida): `dd8e5ed10237531fb341bad4b34d9c528aa81e05`. Executar aquest commit amb la base de dades de laboratori i capturar el resultat real abans de passar al commit de canvi.

Commit de canvi Green previst: `875197f1a281e66fbe1e0386e2c4c027f96a5826`. PR #35. Els termes Red i Green identifiquen la intenció dels commits, no resultats d'execució. Cal executar-los realment i documentar els resultats abans de considerar TF-13 completada.
