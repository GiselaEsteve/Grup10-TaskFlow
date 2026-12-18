# Traçabilitat dels requisits i les amenaces STRIDE

## 1. Objectiu

Establir la relació entre els requisits de TaskFlow definits a l'AA1.1, els fluxos dels diagrames DFD, les amenaces STRIDE, els requisits de seguretat, els controls previstos i les proves que permetran verificar-ne l'eficàcia durant l'AA1.2.

- Projecte: TaskFlow.
- Grup: 10.
- Integrants: Gisela Esteve i Emma Rosendo.
- Issue relacionada: #3.

## 2. Amenaces prioritàries

Es mantenen les tres amenaces classificades com a crítiques i prioritzades a l'AA1.1.

| ID | Categoria STRIDE | Amenaça | Impacte | Probabilitat | Risc |
|---|---|---|---|---|---|
| AM06 | Information Disclosure | Consulta de recursos sense autorització. | 3 | 3 | 9/9 |
| AM07 | Information Disclosure | Descàrrega de documents sense autorització. | 3 | 3 | 9/9 |
| AM10 | Elevation of Privilege | Execució d'operacions reservades a un altre perfil. | 3 | 3 | 9/9 |

La valoració correspon al disseny de l'AA1.1 i no representa una vulnerabilitat confirmada en una aplicació implementada.

## 3. Taula de traçabilitat

| Requisits AA1.1 | Fluxos DFD originals | Amenaça STRIDE | Requisit de seguretat | Control previst | Prova defensiva | Evidència |
|---|---|---|---|---|---|---|
| R03, R06, R07 | F18, F19, F25–F27 | AM06 — Information Disclosure | RS01 | Comprovació al servidor de la identitat i dels permisos de consulta sobre el recurs. | P-AM06: verificació de consultes autoritzades i no autoritzades amb dades fictícies. | Pendent. Issues #12 i #24. |
| R01, R04, R06, R07 | F2B01, F2B03, F2B04, F2B06, F2B10–F2B12, F2B17 | AM07 — Information Disclosure | RS01 | Autorització de la descàrrega segons els permisos sobre la tasca i el document. Accés exclusiu mitjançant l'API. | P-AM07: verificació de descàrregues autoritzades i no autoritzades. | Pendent. Issues #15 i #24. |
| R01, R02, R06 | F14, F22, F35, F2A01–F2A03, F2A06, F2A14 | AM10 — Elevation of Privilege | RS01 | Validació del perfil autenticat, els permisos sobre el recurs i les regles de negoci al servidor. | P-AM10: verificació de les operacions permeses i restringides segons el perfil. | Pendent. Issues #12, #13 i #24. |

Els fluxos indicats corresponen als DFD originals de l'AA1.1.

La correspondència amb els DFD adaptats es documenta a l’annex de R07; els fluxos originals es mantenen.

## 4. Definició de les proves defensives

Les proves es realitzaran exclusivament sobre TaskFlow en un entorn Linux local i amb comptes, projectes, tasques i documents ficticis.

Els identificadors de prova següents permeten relacionar la planificació amb les evidències futures.

### P-AM06 — Autorització de les consultes

**Amenaça:** AM06.

**Requisit de seguretat:** RS01.

**Objectiu:** verificar que el servidor només retorna els recursos que l'usuari autenticat té autorització per consultar.

**Resultats esperats:**

- Les consultes autoritzades retornen les dades previstes.
- Les consultes no autoritzades són rebutjades segons el contracte de l'API.
- Les respostes no exposen informació de recursos restringits.

**Resultat obtingut:** pendent d'execució.

**Evidència:** pendent.

### P-AM07 — Autorització de les descàrregues

**Amenaça:** AM07.

**Requisit de seguretat:** RS01.

**Objectiu:** verificar que els documents associats a les tasques només es poden descarregar quan l'usuari disposa dels permisos corresponents.

**Resultats esperats:**

- La descàrrega autoritzada retorna el document corresponent.
- La descàrrega no autoritzada és rebutjada.
- Els fitxers no són accessibles directament des de la interfície web.

**Resultat obtingut:** pendent d'execució.

**Evidència:** pendent.

### P-AM10 — Autorització segons el perfil

**Amenaça:** AM10.

**Requisit de seguretat:** RS01.

**Objectiu:** verificar que cada perfil únicament pot executar les operacions que li corresponen segons les regles de negoci de TaskFlow.

**Resultats esperats:**

- Les operacions autoritzades són acceptades.
- Les operacions reservades a un altre perfil són rebutjades.
- Els casos rebutjats no modifiquen les dades persistents.

**Resultat obtingut:** pendent d'execució.

**Evidència:** pendent.

## 5. Traçabilitat dels requisits amb les issues

| Requisit | Issues principals | Verificació prevista |
|---|---|---|
| R01 | #7, #8, #12, #14 | Autenticació, gestió de comptes i autorització dels perfils. |
| R02 | #9, #10, #12, #14 | Projectes, assignació de tasques i transicions d'estat. |
| R03 | #11, #12, #18 | Consultes autoritzades i comentaris. |
| R04 | #15, #16, #18, #24 | Gestió de documents i validació dels permisos. |
| R05 | #6, #8, #9, #11, #16 | Integració de la interfície React. |
| R06 | #6, #12, #13, #24, #25 | API REST, validació, permisos i contracte HTTP. |
| R07 | #4, #5, #6, #17, #24 | Persistència, separació de les bases i registre intern. |

## 6. Seguiment dels requisits de seguretat

| Requisit | Amenaces relacionades a l'AA1.1 | Control previst | Estat |
|---|---|---|---|
| RS01 | AM02, AM06, AM07, AM10 | Autorització per perfil i recurs al servidor. | Pendent de verificar. |
| RS02 | AM04, AM05 | Registre intern dels canvis d'estat i de les eliminacions de documents. | Pendent de verificar. |
| RS03 | AM03, AM08 | Validació de fitxers i límits de mida i quantitat. | Pendent de verificar. |
| RS04 | AM01 | Protecció de credencials, sessions i comunicacions. | Pendent de verificar. |
| RS05 | AM08, AM09 | Limitació de peticions i control de la disponibilitat. | Pendent de verificar. |

## 7. Controls addicionals exigits a l'AA1.2

| Control | Issue relacionada | Estat |
|---|---|---|
| Separació de taskflow_app i taskflow_audit | #4, #5 | Pendent. |
| Credencials SQL diferenciades i permisos mínims | #4 | Pendent. |
| Consultes parametritzades | #24 | Pendent. |
| Protecció de contrasenyes | #7 | Pendent. |
| Registre d'inicis de sessió fallits | #17 | Pendent. |
| Registre dels canvis d'estat | #17 | Pendent. |
| Registre de les eliminacions de documents (RS02) | #17 (vinculació a confirmar) | Pendent. |
| Criptografia aplicada a una dada de negoci | #19, #21, #22 | Pendent. |
| Reproducció de la versió final en Linux | #28 | Pendent. |

## 8. Registre d'evidències

Les evidències s'incorporaran després de l'execució real de les proves.

| Prova | Data d'execució | Resultat esperat | Resultat obtingut | Commit o PR | Evidència |
|---|---|---|---|---|---|
| P-AM06 | Pendent | Autorització correcta de les consultes. | Pendent | Pendent | Pendent |
| P-AM07 | Pendent | Autorització correcta de les descàrregues. | Pendent | Pendent | Pendent |
| P-AM10 | Pendent | Autorització correcta segons el perfil. | Pendent | Pendent | Pendent |

No es considerarà que un control és efectiu fins que existeixi una prova executada i una evidència verificable.

## 9. Dependències i limitacions pendents

- Adaptació dels DFD i dels models de dades a R07.
- Confirmació del contracte de l'API.
- Implementació dels controls de seguretat.
- Selecció del control criptogràfic de negoci.
- Execució dels dos cicles TDD.
- Incorporació dels resultats reals de les proves.

La planificació de les proves no constitueix una evidència de la seva execució.

### 9.1. Riscos pendents de revisió

Els identificadors RP són propostes de seguiment documental i no substitueixen les amenaces STRIDE originals. No són vulnerabilitats confirmades ni riscos acceptats.

| ID | Risc o dependència | Seguiment previst |
|---|---|---|
| RP01 | Aïllament efectiu entre bases no verificat. | TF-04: verificar permisos SQL i separació d'accessos. |
| RP02 | FK del gestor present a projects.manager_id; perfil i compte actiu pendents de validar. | TF-05: contrastar el model amb l'AA1.1. |
| RP03 | Validació de transicions i permisos pendent d'implementar. | Backend i TDD 1: verificar operacions autoritzades i rebutjades. |
| RP04 | Contracte API pendent d'acordar. | Backend, frontend i TDD: acordar entrades, respostes i errors. |
| RP05 | Comportament davant una fallada del registre intern no definit. | Bases de dades i backend: acordar i verificar el tractament de les fallades d'auditoria. |
| RP06 | Control criptogràfic de negoci pendent de seleccionar. | Issue #19 i TDD 2 (#22). |
| RP07 | Correspondència estàtica revisada; tasks.description existeix. Diferències funcionals i migració pendents. | TF-05: revisar sense modificar el model fins que hi hagi acord. |
| RP08 | DFD adaptats versionats a 18e424a; revisió d’equip pendent. | TF-05: actualitzar només els diagrames i fluxos afectats. |

## 10. Documents de referència

- AA1.1 — TaskFlow_Memoria_AA1.pdf, apartats 5.6, 5.7, 5.10 i 6.4.
- AA1.1 — TaskFlow_DFD_N0_N1_N2.drawio.
- AA1.2 — Desenvolupament segur de l'aplicació.
- GitHub Issues — Grup10-TaskFlow.

## 11. Traçabilitat complementària de R07

| Requisits | Fluxos | Amenaça relacionada | Control previst | Prova proposada | Evidència |
|---|---|---|---|---|---|
| R01, R07, RS04 | F37 | AM01 (relació complementària) | LOGIN_FAILED sense secrets | P-R07-01: inici fallit i registre coherent | Pendent |
| R02, R07, RS02 | F38, F2A15 | AM04 (relació complementària) | TASK_STATUS_CHANGED amb actor i recurs | P-R07-02: transició autoritzada i registre | Pendent |
| R04, R07, RS02 | F39, F2B19 | AM05 (relació complementària) | FILE_DELETED i conservació del registre | P-R07-03: eliminació autoritzada i persistència | Pendent |
| R07 | F37–F39, F2A15, F2B19 | Control transversal | Aïllament i permisos SQL | P-R07-04: connexions pròpies i creuades, inserció i denegació de lectura/modificació | Pendent |

Les associacions noves són propostes de traçabilitat, no una reclassificació STRIDE. Els identificadors de prova resten pendents de coordinació amb TDD. AM06 es recolza en project_members i tasks; AM07 en files.task_id i l'autorització sobre la tasca; AM10 en accounts.role, accounts.active i les relacions de responsabilitat. Cap FK substitueix l'autorització del servidor. Els scripts integrity.sql i permissions.sql existeixen a 407467c; no s'han executat en aquesta revisió. Cal provar també fallades d'auditoria i coherència dels esdeveniments. Vegeu docs/adaptacio-r07.md per a les dependències del model.
