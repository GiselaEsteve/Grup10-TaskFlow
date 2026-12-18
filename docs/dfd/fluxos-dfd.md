# TF-05 — Fluxos DFD afectats per R07

Estat: proposta de disseny pendent de validació de l'equip; visualització correcta comunicada per l'usuària.
Referència: `TaskFlow_DFD_N0_N1_N2.drawio` de l'AA1.1. Es mantenen els identificadors i les connexions originals.

| Flux nou | Origen | Destí | Dades | Requisits |
|---|---|---|---|---|
| F37 | P2 | D7 | Inici de sessió fallit | R01, R07, RS04 |
| F38 | P3 | D7 | Canvi d'estat de tasca | R02, R07, RS02 |
| F39 | P5 | D7 | Eliminació de document | R04, R07, RS02 |
| F2A15 | P3.4 | D7 | Detall de F38 | R02, R07, RS02 |
| F2B19 | P5.4 | D7 | Detall de F39 | R04, R07, RS02 |

Els fluxos nous són d'escriptura del registre intern des del servidor. Els fluxos de nivell 2 detallen els de nivell 1; no impliquen duplicar els esdeveniments. D7 representa la base `taskflow_audit` i la taula `audit_events` del commit 407467c. D1–D5 continuen a `taskflow_app` i D6 continua al volum persistent local.

N0 conserva els sis fluxos externs: només s'actualitza el text de P0. N1 incorpora tres fluxos, N2A i N2B un cadascun. Les referències AM06, AM07 i AM10 de TF-03 no es renumeren.

## Comprovacions

S'ha comprovat la lectura XML, la conservació de tots els identificadors i de les cel·les dels fluxos originals, la unicitat dels identificadors per pàgina i l'existència dels extrems de cada connexió. N0: 6→6; N1: 26→29; N2A: 14→15; N2B: 18→19.

Pendent: revisió de l'equip i verificació efectiva del model SQL. La visualització correcta ha estat comunicada per l'usuària. No s'han executat proves funcionals ni de seguretat.

## Correspondència física

| Magatzem | Persistència física de referència |
|---|---|
| D1 | `taskflow_app.accounts` |
| D2 | `taskflow_app.projects`, `taskflow_app.project_members` |
| D3 | `taskflow_app.tasks` |
| D4 | `taskflow_app.comments` |
| D5 | `taskflow_app.files` |
| D6 | Volum persistent local, fora de SQL |
| D7 | `taskflow_audit.audit_events` |

Referència versionada: `407467c`. Els identificadors SQL són `bigint`; els perfils físics són `ADMIN`, `MANAGER`, `MEMBER`. Els estats són `PENDENT`, `EN_PROCES`, `EN_REVISIO`, `COMPLETADA`. Aquestes equivalències no modifiquen el contracte HTTP. La representació dels identificadors a Java i JavaScript resta pendent de coordinació.

F37: `LOGIN_FAILED`; F38 i F2A15: `TASK_STATUS_CHANGED`; F39 i F2B19: `FILE_DELETED`. No es dupliquen esdeveniments entre nivells.
