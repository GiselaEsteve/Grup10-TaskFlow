# F3 — Pla de validació (21/12/2026)

F2 integrada a develop amb PR #36, #37 i #35 i evidències reals del 18/12. F3 es prepara a partir del ZIP de referència, mantenint el TDD F2 i Vite 8.4.4. Data prevista de lliurament: 23/12/2026.

## Proves a executar a Kali

1. Amb la base de dades activa, executar `bash scripts/permisos-f3.sh` (no elimina dades). Verifica permisos mínims representatius i la separació entre bases.
2. Arrencar backend i executar `python3 scripts/proves-f2.py`, `python3 scripts/proves-tdd-http.py`, `python3 scripts/proves-f3.py` i `mvn -B -f backend/pom.xml test` amb `.env` carregat localment. No mostrar credencials a les captures.
3. React: `npm ci`, `npm audit`, `npm run build`, `npm run dev`. CU01 gestora crea projecte, incorpora membre i assigna; CU02 membre inicia, comenta, puja fitxer TXT fictici, descarrega i envia a revisió; CU03 gestora consulta comentari i document, retorna o completa tasca i elimina un document de prova. Captures amb dades fictícies.
4. Complementar TF-07/08/12: respostes d'error genèriques, llistat de comptes sense hash, denegació a admin i membre extern de documents, CSRF incorrecte, recorregut autoritzat. Relació AM06/AM07/AM10 segons traçabilitat. No és auditoria exhaustiva.

## Resultats esperats

- Càrregues TXT/PDF vàlides 201 i descàrrega autoritzada 200 (mateixos bytes); 400 per format/nom/quantitat incorrectes, 413 per mida superior a 5 MiB. PDF només signatura de capçalera, no anàlisi de malware.
- Denegació 401 sense sessió i 403 per perfil, recurs o CSRF incorrectes, 404 quan s'elimina el fitxer. Directori privat no servit per HTTP. UUID intern no exposat en resposta.
- Persistència de metadades i volum local; registre separat d'inici de sessió fallit, transicions i eliminacions amb hora, acció/resultat i UUID de petició, actor/recurs quan escau. Cap camp de secrets ni cos.
- Permisos SQL ajustats per operació. No hi ha transacció distribuïda entre dues BD i fitxer. Només s'avaluen els casos provats.
- HMAC diferit F4: `PENDENT_F4` és un marcador no criptogràfic, no afirmar integritat autenticada. Els fitxers d'aquesta etapa es tractaran explícitament en F4 (rebutjar sense etiqueta vàlida i tornar a pujar els documents ficticis; no signar automàticament bytes antics).

## Estat real
Permisos, HTTP F3/F2, regressió TDD, JUnit i recorreguts React CU01–CU03 executats a Kali amb resultat correcte; vegeu `evidencies/f3-revisio-2026-12-21.md`. Validació complementària el 21/12: `npm audit` 0 vulnerabilitats detectades, build Vite 8.4.4 correcte; React rebutja el TXT buit amb «Dades no vàlides». Captures 17–18. Pendent revisió humana. No es declara cap prova F3 superada sense sortida real. El registre de decisions personals `docs/decisions.md` és autoria de l'equip i no es modifica per IA.
