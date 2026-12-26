# Matriu de revisió AA1.2 — 21/12/2026
TF-26 · Revisió assistida per IA, pendent de contrast de les integrants. Actualització d'evidències: 26/12/2026. Referència: enunciat AA1.2 Desenvolupament Segur, rúbrica de cinc blocs de quatre indicadors (20). Cada indicador val fins a 5 punts; la puntuació i els mínims corresponen al professor. No és una nota anticipada. Estat: E = evidència directa en l'abast indicat; P = parcial/pendent revisió; M = mancança.

| Indicador (resum) | Estat | Evidència real o mancança |
|---|---|---|
| P1 Abast prioritzat i tres amenaces | E | docs/abast-mvp.md; docs/tracabilitat.md: AM06/07/10, DFD, RS, proves F2/F3 i F4 |
| P2 Funcionalitats i acceptació | E | Issues #1–30 i abast; R01–R07 revisats a docs/revisio-mvp-f4.md |
| P3 Fites i dates | E | ESTAT_PROJECTE.md, evidencies/f1-validacio-kali-2026-12-18.md, evidencies/f2-revisio-2026-12-18.md, evidencies/f3-tancament-2026-12-21.md i F4 |
| P4 Desviacions i riscos | P | docs/riscos-pendents.md i pla-nadal.md; falta valoració/acceptació humana de riscos |
| C1 Aportació identificable per persona | P | Gisela aporta execucions Kali; compte erosnij aprovacions #31–37 i #39–41; no es prova aportació tècnica individual completa ni autoria amb configuració git local |
| C2 Comunicació professional | P | Issues i PR amb objectius, criteris i resultats; aprovacions anteriors sense text, convé comentaris humans substantius |
| C3 PR i GitFlow | E | develop 948fe8b; PR #31–44 integrades; release/main finals pendents |
| C4 Claredat i historial | E | noms TF, branques features, commits Red/Green/refactor i documentació versionada; release pendent |
| A1 Problema i alternatives | P | abast-mvp, proposta-criptografia-f4; falta relat de l'equip al document exclusivament humà |
| A2 Justificació de criteris tècnics | P | proposta criptogràfica, docs/proves-rs05.md detallen propietat i llindars; justificació humana pendent |
| A3 Contrast de propostes IA/humanes | M | docs/us-ia.md i registre-us-ia.pdf acrediten el procés d'IA; el contrast de decisions humanes continua pendent; no s'inventa deliberació humana |
| A4 Verificació i límits | E | evidències F2/F3/F4 i riscos; 12/12 Maven, persistència, HMAC, 429 i límits explícits |
| S1 Circuit React/API/SQL i MVP | E | docs/revisio-mvp-f4.md; captures F2/F3 i resultats F4: rols, estats, consultes, text i fitxers |
| S2 Dues bases i registre | E | database/schema/app.sql, audit.sql, permisos-app.sql; F3 LOGIN/TASK_STATUS/FILE_DELETE, persistència F4 |
| S3 Autorització, validació i fitxers | E | F2/F3 i 56c13b9: 401/403/404, 400/413 i controls; HTTP local no és desplegament segur de producció |
| S4 Control criptogràfic | E | HMAC-SHA-256: Red ded1f9d, Green 3ca44a8, refactor a372d8b; 409 a 56c13b9; no xifrat ni metadades |
| T1 Dos cicles traçables | E | docs/tdd-f2.md i docs/tdd-f4.md, commits i captures originals Red/Green/refactor a evidencies/f4-captures; no reexecutar Red a release |
| T2 HTTP vàlid i denegat | E | scripts/proves-f2.py, proves-tdd-http.py i proves-f3.py; 200/201 i negatives esperades en regressió |
| T3 Criptografia, persistència, auditoria | E | 56c13b9: HMAC 409, bytes/restauració 200; mateixa fixture postreinici i mateixos dos esdeveniments, Maven 12/12 |
| T4 Reproducció altre Linux | M | TF-28 pendent clon net, SHA, build i proves en altra màquina/VM; Kali de Gisela no acredita independència |

## Tres requisits indispensables
1. Release accessible i reproduïble amb build i dues bases en Linux: **pendent**. Preparació Maven/npm i dues bases provades al laboratori, però manca build final a build/, clon independent i release.
2. Controls de seguretat efectius: **evidència tècnica local** (permís/validació, fitxers, integritat, registre i pressupost login); revisió/versió final pendents. No es proclama cobertura absoluta.
3. Metodologia IA agèntica amb captures o historial: **documentat, pendent de revisió humana final**. [registre-us-ia.pdf](registre-us-ia.pdf) conté els vuit prompts, resums de resposta i vuit captures originals de conversa; docs/us-ia.md en registra el seguiment. Les 40 captures tècniques de F4 es troben a [l'índex d'evidències](../evidencies/f4-captures/INDEX_CAPTURES.md). No s'afirma que el PDF sigui l'historial íntegre.

Els tres mínims són obligatoris a més del llindar de qualificació (50/100). No es declara assolit el lliurament. El document docs/decisions.md correspon exclusivament a les integrants; no s'ha creat ni modificat amb IA. 
## Passos finals
- PR #42, #43 i #44 integrades el 22/12; revisar la nova candidata documental de TF-25/26.
- Contrast de decisions, aportacions i riscos per les dues integrants; revisar les evidències IA i F4 incorporades; no atribuir contribucions no acreditades.
- TF-27 build de candidata des de develop, TF-28 clon en Linux independent, TF-29 tag v1.0.0-aa1.2 i release, TF-30 TXT amb enllaç final al campus abans del 04/01/2027 23:59.
