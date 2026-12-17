# Estat actual del projecte TaskFlow – AA1.2

**Darrera actualització:** 17/12/2026  
**Fita activa:** F1 — Preparació del projecte.

## 1. Informació general

- **Projecte:** TaskFlow.
- **Assignatura:** Programació Segura.
- **Activitat:** AA1.2 — Desenvolupament segur de l'aplicació.
- **Centre:** ENTI-UB.
- **Grup:** 10.
- **Integrants:** Gisela Esteve i Emma Rosendo.
- **Entorn de desenvolupament:** Kali Linux i Visual Studio Code.
- **Control de versions:** Git i GitHub.
- **Metodologia:** GitFlow i Test-Driven Development (TDD).
- **Repositori oficial:** https://github.com/GiselaEsteve/Grup10-TaskFlow
- **Directori local:** `~/Grup10-TaskFlow`.
- **Projecte de seguiment:** TaskFlow — AA1.2.
- **Data del lliurament final:** 04/01/2027, a les 23.59 h.
- **Etiqueta prevista de la release final:** `v1.0.0-aa1.2`.

El repositori oficial de GitHub constitueix la font de referència del codi del projecte.

El desenvolupament ha de mantenir la continuïtat amb el disseny de l'AA1.1, respectant els requisits R01–R07, els casos d'ús originals i els requisits de seguretat associats.

## 2. Tecnologies

### Tecnologies previstes

- Frontend: React i Vite.
- Backend: Java i Spring Boot.
- Autenticació i autorització: Spring Security.
- Persistència: PostgreSQL.
- Construcció del backend: Maven.
- Gestió de dependències del frontend: npm.
- Control de versions: Git i GitHub.
- Entorn de desenvolupament: Kali Linux i Visual Studio Code.

### Versions instal·lades i verificades

| Eina | Versió | Estat |
|---|---|---|
| OpenJDK | 25.0.5.1 | Verificada |
| Javac | 25.0.5.1 | Verificada |
| Apache Maven | 3.9.16 | Verificada |
| Node.js | 24.22.2 | Verificada |
| npm | 12.2.2 | Verificada |
| PostgreSQL | 18.4 | Verificada |
| Nucli Linux | 6.19.14-kali-amd64 | Verificat |
| Git | Pendent de registrar la versió | Operatiu |
| Visual Studio Code | Pendent de registrar la versió | Operatiu |
| React | Pendent de concretar | No verificat |
| Vite | Pendent de concretar | No verificat |
| Spring Boot | Pendent de concretar | No verificat |
| Spring Security | Pendent de concretar | No verificat |

Les versions instal·lades de l'entorn no impliquen que les dependències de l'aplicació estiguin configurades.

La selecció definitiva de les versions i dependències de React, Vite i Spring Boot s'haurà de coordinar abans de generar els projectes.

## 3. Arquitectura

### Arquitectura prevista

- React consumeix exclusivament l'API REST de Spring Boot.
- Spring Boot centralitza la lògica de negoci, la validació, l'autenticació i l'autorització.
- El servidor controla els permisos segons el perfil i el recurs.
- React no accedeix directament a les bases de dades.
- Els fitxers es desen en un volum persistent local i s'hi accedeix mitjançant operacions autoritzades de l'API.
- Les dades de negoci i el registre intern es mantenen en dues bases de dades independents.

### Bases de dades existents

| Base de dades | Propietari | Finalitat | Estat |
|---|---|---|---|
| `taskflow_app` | `taskflow_app_user` | Dades de negoci | Existeix |
| `taskflow_audit` | `taskflow_audit_user` | Registre intern | Existeix |

### Configuració PostgreSQL verificada

- Versió: PostgreSQL 18.4.
- Clúster: `18/main`.
- Port: `5432`.
- Estat del clúster: `online`.
- Codificació de les bases de TaskFlow: UTF8.
- Proveïdor de col·lació: libc.
- Configuració regional: `en_US.UTF-8`.
- Versió de col·lació de les bases de TaskFlow: 2.43.
- Arrencada automàtica del servei: desactivada.

S'ha verificat que PostgreSQL respon correctament a les consultes SQL locals.

Les connexions des de Spring Boot encara no estan implementades ni verificades.

### Incidència de col·lació

S'ha detectat una discrepància entre la versió de col·lació registrada (2.42) i la versió proporcionada pel sistema operatiu (2.43) a les bases de dades següents:

- `postgres`.
- `template0`.
- `template1`.

Les bases `taskflow_app` i `taskflow_audit` no presenten aquesta discrepància.

El manteniment de les bases de dades del sistema queda pendent. No s'han realitzat modificacions per corregir aquesta incidència.

## 4. Perfils i estats

### Perfils d'usuari

| Perfil funcional | Valor SQL verificat | Responsabilitat prevista |
|---|---|---|
| Administrador | `ADMINISTRADORA` | Gestió de comptes i perfils |
| Gestor | `GESTORA` | Gestió de projectes, membres i tasques |
| Membre | `MEMBRE` | Execució de tasques, comentaris i documents |

Cal respectar els valors existents del model SQL fins que s'acordi qualsevol modificació.

L'administrador no ha de disposar automàticament d'accés als recursos de tots els projectes.

### Estats funcionals de les tasques

Es mantenen els quatre estats del disseny de l'AA1.1:

1. Pendent.
2. En procés.
3. En revisió.
4. Completada.

### Transicions previstes

| Estat inicial | Estat final | Actor autoritzat |
|---|---|---|
| Pendent | En procés | Membre assignat |
| En procés | En revisió | Membre assignat |
| En revisió | Completada | Gestor autoritzat |
| En revisió | En procés | Gestor autoritzat |

Aquestes transicions corresponen al disseny funcional previst. Encara no s'ha verificat la seva implementació al servidor.

Els estats funcionals de TaskFlow no s'han de confondre amb els estats de seguiment de GitHub Projects.

## 5. Estat de les funcionalitats

| Requisit | Funcionalitat | Estat actual |
|---|---|---|
| R01 | Comptes, perfils i sessions | Model SQL parcial existent. Autenticació i sessions pendents. |
| R02 | Projectes, membres, tasques i estats | Model SQL parcial existent. Lògica de negoci i transicions pendents. |
| R03 | Consultes i comentaris | Pendent d'implementar i verificar. |
| R04 | Gestió de documents | Pendent d'implementar i verificar. |
| R05 | Frontend React | Eines instal·lades. No s'ha identificat codi versionat. |
| R06 | API REST Spring Boot | Eines instal·lades. No s'ha identificat codi versionat. |
| R07 | Persistència i registre intern | Dues bases existents i persistència SQL parcial. Registre intern i separació efectiva de permisos pendents. |

### Casos d'ús prioritaris

- CU01: creació i organització d'un projecte.
- CU02: execució d'una tasca assignada.
- CU03: revisió d'una tasca.

També es preveu verificar una acció pròpia del perfil administrador.

### Estat global de la implementació

No s'ha verificat cap recorregut funcional complet de l'aplicació.

L'existència de taules i registres a PostgreSQL no acredita per si mateixa el compliment dels requisits funcionals.

## 6. Model de dades

### 6.1. Estat existent de taskflow_app

S'han identificat quatre taules a l'esquema `public`:

| Taula | Propietari | Nombre de registres |
|---|---|---:|
| `comptes` | `taskflow_app_user` | 3 |
| `projectes` | `taskflow_app_user` | 3 |
| `projectes_membres` | `taskflow_app_user` | 2 |
| `tasques` | `taskflow_app_user` | 2 |
| **Total** | | **10** |

El caràcter fictici dels registres encara està pendent de confirmar.

L'origen de la configuració SQL existent no està acreditat. No s'atribueix la seva creació a cap integrant.

### 6.2. Taula comptes

| Camp | Tipus | Restriccions verificades |
|---|---|---|
| `id` | integer | PK, identitat, NOT NULL |
| `nom_usuari` | varchar(80) | UNIQUE, NOT NULL |
| `contrasenya_hash` | text | NOT NULL |
| `rol` | varchar(20) | NOT NULL, CHECK |
| `actiu` | boolean | NOT NULL, DEFAULT true |

La restricció del camp `rol` permet exclusivament els valors `ADMINISTRADORA`, `GESTORA` i `MEMBRE`.

L'existència del camp `contrasenya_hash` no acredita que s'hagi aplicat correctament una funció específica de protecció de contrasenyes.

### 6.3. Taula projectes

| Camp | Tipus | Restriccions verificades |
|---|---|---|
| `id` | integer | PK, identitat, NOT NULL |
| `nom` | varchar(120) | NOT NULL, CHECK de nom no buit |
| `gestora_usuari` | text | NOT NULL |

El camp `gestora_usuari` no disposa d'una clau forana cap a `comptes`.

Cal revisar aquesta característica abans de modificar el model.

### 6.4. Taula projectes_membres

| Camp | Tipus | Restriccions verificades |
|---|---|---|
| `projecte_id` | integer | PK composta, FK, NOT NULL |
| `compte_id` | integer | PK composta, FK, NOT NULL |

Relacions verificades:

- `projecte_id` referencia `projectes.id`, amb `ON DELETE CASCADE`.
- `compte_id` referencia `comptes.id`.
- La clau primària composta impedeix duplicar una mateixa relació entre projecte i compte.

### 6.5. Taula tasques

| Camp | Tipus | Restriccions verificades |
|---|---|---|
| `id` | integer | PK, identitat, NOT NULL |
| `titol` | text | UNIQUE, NOT NULL |
| `estat` | text | NOT NULL, DEFAULT 'Pendent' |
| `projecte_id` | integer | Admet NULL, FK composta |
| `compte_assignat_id` | integer | Admet NULL, FK composta |
| `termini` | date | Admet NULL |

Restriccions verificades:

- `tasques_assignacio_completa_ck`: el projecte, el compte assignat i el termini han d'estar tots informats o tots ser nuls.
- `tasques_membre_projecte_fk`: clau forana composta cap a `projectes_membres`.
- `tasques_titol_key`: unicitat global del títol.

La clau forana composta garanteix que el compte assignat pertany al projecte quan l'assignació està informada.

### 6.6. Relacions verificades

- `comptes` 1:N `projectes_membres`.
- `projectes` 1:N `projectes_membres`.
- `projectes_membres` 1:N `tasques`, amb assignació opcional des de la tasca.

### 6.7. Estat de taskflow_audit

La base de dades existeix, però no s'han identificat taules visibles mitjançant la consulta realitzada amb `\dt`.

El model del registre intern encara està pendent de verificar o implementar.

El registre haurà d'incloure, com a mínim:

- Inicis de sessió fallits.
- Canvis d'estat de les tasques.
- Data i hora.
- Acció.
- Resultat.
- Identificador de la petició.
- Identificadors de l'actor i del recurs, quan siguin aplicables.

No s'hauran de registrar contrasenyes, tokens ni cossos de peticions.

### 6.8. Aspectes pendents de revisar

- Integritat referencial de `gestora_usuari`.
- Restricció dels valors permesos a `tasques.estat`.
- Possibilitat de crear tasques sense assignació.
- Unicitat global del títol de les tasques.
- Model de comentaris.
- Model de documents.
- Model del registre intern.
- Correspondència amb els DFD de l'AA1.1.
- Adaptació dels DFD a R07.
- Credencials diferenciades.
- Permisos efectius dels rols SQL.
- Separació efectiva dels accessos entre les bases.
- Existència de scripts SQL reproduïbles.
- Confirmació del caràcter fictici de les dades.

Aquestes observacions no constitueixen vulnerabilitats confirmades.

No s'ha d'eliminar, recrear ni modificar el model existent sense revisar-lo prèviament i acordar els canvis necessaris.

Les tasques relacionades amb aquesta revisió són TF-04 i TF-05.

## 7. Contracte de l'API

El contracte definitiu de l'API REST encara està pendent d'incorporar.

No s'han identificat endpoints implementats ni codi Spring Boot versionat a les branques revisades.

Abans d'implementar l'API caldrà acordar:

- Endpoints i mètodes HTTP.
- Estructura de les peticions i respostes.
- Codis d'estat HTTP.
- Validació de les entrades.
- Autenticació i gestió de sessions.
- Autorització per perfil i recurs.
- Tractament dels errors.
- Transicions d'estat.
- Gestió de documents.
- Integració amb el registre intern.
- Correspondència amb el model SQL.

No es definiran endpoints incompatibles ni es modificarà el contracte sense coordinar-ho amb els chats responsables del backend, frontend i seguretat.

## 8. TDD i seguretat

### 8.1. Cicles TDD

| Cicle | Objectiu | Issue | Estat |
|---|---|---|---|
| TDD 1 | Contracte HTTP o autorització | TF-13 (#13) | Pendent |
| TDD 2 | Control criptogràfic de negoci | TF-22 (#22) | Pendent |

Cada cicle haurà d'acreditar les fases Red, Green i Refactor, amb els resultats reals de les proves i l'historial Git corresponent.

No es reconstruiran artificialment els cicles TDD sobre funcionalitats ja implementades.

### 8.2. Amenaces STRIDE prioritàries

| Amenaça | Categoria | Descripció resumida | Estat |
|---|---|---|---|
| AM06 | Information Disclosure | Consulta de recursos sense autorització | Planificada |
| AM07 | Information Disclosure | Descàrrega de documents sense autorització | Planificada |
| AM10 | Elevation of Privilege | Execució d'operacions reservades a un altre perfil | Planificada |

La documentació de traçabilitat està publicada a la branca de TF-03, pendent de revisió i integració.

### 8.3. Controls de seguretat

| Control | Estat |
|---|---|
| Autorització per perfil i recurs | Pendent |
| Consultes SQL parametritzades | Pendent de verificar |
| Protecció de contrasenyes | Pendent de verificar |
| Validació dels fitxers | Pendent |
| Descàrregues autoritzades | Pendent |
| Validació de les transicions d'estat | Pendent |
| Separació de les bases de dades | Existència verificada; aïllament pendent |
| Registre intern traçable | Pendent |
| Control criptogràfic de negoci | Pendent de seleccionar |
| Proves defensives | Pendent |

No s'ha acreditat encara l'eficàcia dels controls de seguretat de l'aplicació.

## 9. Estat de GitHub

### 9.1. Configuració del repositori

- Repositori oficial creat.
- Identitat Git de Gisela Esteve configurada i verificada.
- Autenticació GitHub des de Kali Linux verificada.
- Primer commit creat i publicat.
- Branques `main` i `develop` creades i publicades.
- Ruleset de protecció de branques creat amb estat Active.
- GitHub Projects configurat.
- Sis fites creades.
- Onze etiquetes actives.
- Trenta issues creades.
- Invitació d'Emma pendent d'acceptació.
- Invitació del professor pendent i fora de termini.

### 9.2. Branques verificades

| Branca | Darrer commit verificat | Estat |
|---|---|---|
| `main` | `c8bdbc4` | Publicada |
| `develop` | `c8bdbc4` | Publicada |
| `features/tf-03-abast-tracabilitat` | `7409e9d` | Publicada, pendent d'integració |

Darrera branca local activa verificada:

`features/tf-03-abast-tracabilitat`

Abans de començar qualsevol tasca nova cal comprovar l'estat actualitzat del repositori i crear la branca corresponent a partir de `develop`.

No s'han d'introduir canvis d'altres issues a la branca de TF-03.

### 9.3. Historial de commits verificats

| Commit | Autora | Missatge |
|---|---|---|
| `c8bdbc4` | Gisela Esteve | Inicialitza l'estructura del repositori TaskFlow (#2) |
| `7409e9d` | Gisela Esteve | Defineix l'abast del MVP i la traçabilitat STRIDE (#3) |

### 9.4. Pull Requests

| PR | Issue | Branca d'origen | Destinació | Estat |
|---|---|---|---|---|
| #31 | TF-03 | `features/tf-03-abast-tracabilitat` | `develop` | Oberta, pendent d'aprovació |

Enllaç: https://github.com/GiselaEsteve/Grup10-TaskFlow/pull/31

GitHub indica que es requereix almenys una revisió favorable.

Encara no s'ha realitzat cap merge de la PR ni s'ha acreditat cap aprovació d'Emma.

### 9.5. Protecció de branques

Ruleset: **Protecció de main i develop**.

- Estat: Active.
- Branques protegides: `main` i `develop`.
- Llista d'excepcions: buida.
- Restricció de l'eliminació de branques.
- Bloqueig de force push.
- Pull Requests obligatòries.
- Una aprovació obligatòria.
- Invalidació d'aprovacions antigues quan s'incorporen nous canvis.
- Resolució de converses de revisió abans del merge.

Es recomana utilitzar Merge Commit per conservar l'historial dels commits i facilitar la traçabilitat del TDD.

La selecció exclusiva d'aquest mètode d'integració encara està pendent de confirmar.

### 9.6. Fitxers versionats

| Fitxer | Branca on està disponible | Estat |
|---|---|---|
| `.gitignore` | main, develop i branca TF-03 | Versionat |
| `README.md` | main, develop i branca TF-03 | Versionat |
| `docs/abast-mvp.md` | Branca TF-03 | Pendent d'integració |
| `docs/tracabilitat.md` | Branca TF-03 | Pendent d'integració |

El commit de TF-03 incorpora:

- `docs/abast-mvp.md`: 264 línies.
- `docs/tracabilitat.md`: 159 línies.
- Total: 423 línies afegides.

No s'ha identificat codi React, Spring Boot ni scripts SQL versionats a les branques revisades.

### 9.7. GitHub Projects

Estats configurats:

- Pendent.
- En curs.
- En revisió.
- Bloquejada.
- Completada.

Camps personalitzats:

| Camp | Tipus |
|---|---|
| Prioritat | Single select |
| Data límit | Date |
| Requisit | Text |
| Evidència | Text |

Prioritats previstes:

- Crítica.
- Alta.
- Mitjana.
- Baixa.

### 9.8. Fites del projecte

| Fita | Data límit oficial | Issues planificades |
|---|---|---:|
| F1 — Preparació del projecte | 11/12/2026 | 6 |
| F2 — Recorreguts principals i TDD 1 | 18/12/2026 | 8 |
| F3 — Fitxers i registre intern | 23/12/2026 | 6 |
| F4 — Criptografia i TDD 2 | 30/12/2026 | 6 |
| F5 — Tancament tècnic i release | 30/12/2026 | 3 |
| F6 — Lliurament final | 04/01/2027 | 1 |
| **Total** | | **30** |

La divisió en sis fites correspon a l'organització interna del projecte segons el calendari del professor.

Només es preveu publicar una release final.

### 9.9. Estat de les issues de F1

| Issue | Tasca | Responsable prevista | Estat de seguiment |
|---|---|---|---|
| TF-01 (#1) | Revisar l'estat inicial del repositori | Gisela | Completada |
| TF-02 (#2) | Organitzar el repositori i configurar GitFlow | Gisela | En curs |
| TF-03 (#3) | Definir l'abast i la traçabilitat del MVP | Gisela | En revisió |
| TF-04 (#4) | Configurar les dues bases de dades PostgreSQL | Emma | Configuració parcial existent, pendent de validació |
| TF-05 (#5) | Adaptar el model de dades i els DFD a R07 | Emma | Pendent |
| TF-06 (#6) | Preparar i verificar el circuit React–API–SQL | Gisela | En curs |

Els estats de TF-04 i TF-06 descriuen el seguiment tècnic actual. Cal confirmar que les actualitzacions corresponents s'han aplicat al tauler de GitHub Projects.

Les issues de F2 a F6 es mantenen pendents.

### 9.10. Progrés del projecte

| Indicador | Resultat |
|---|---:|
| Issues creades | 30/30 |
| Issues completades i verificades | 1/30 |
| Progrés global de tancament d'issues | 3,33 % |
| Issues completades de F1 | 1/6 |
| Progrés de tancament de F1 | 16,67 % |
| Commits verificats | 2 |
| Branques publicades | 3 |
| Pull Requests obertes | 1 |
| Pull Requests integrades | 0 |
| Releases publicades | 0 |

Aquests percentatges corresponen al tancament d'issues, no al percentatge real d'implementació de l'aplicació.

## 10. Proves i evidències

### 10.1. Comprovacions realitzades

| Identificador de seguiment | Comprovació | Resultat |
|---|---|---|
| EV-01 | Clonació del repositori inicial | Correcta |
| EV-02 | Revisió de branques, commits i fitxers inicials | Correcta |
| EV-03 | Configuració de la identitat Git de Gisela | Correcta |
| EV-04 | Creació del primer commit | Correcta |
| EV-05 | Publicació de main | Correcta |
| EV-06 | Publicació de develop | Correcta |
| EV-07 | Sincronització de branques locals i remotes | Correcta |
| EV-08 | Creació del Ruleset | Correcta |
| EV-09 | Creació de la branca TF-03 | Correcta |
| EV-10 | Publicació del commit 7409e9d | Correcta |
| EV-11 | Revisió dels fitxers incorporats a TF-03 | Correcta |
| EV-12 | Comprovació d'espais en blanc amb Git | Sense errors detectats |
| EV-13 | Creació de la PR #31 | Correcta |
| EV-14 | Verificació de les eines instal·lades | Correcta |
| EV-15 | Inici del servei PostgreSQL | Correcta |
| EV-16 | Consulta SELECT version() | Correcta, amb avís de col·lació |
| EV-17 | Comprovació de les bases de dades | Dues bases de TaskFlow existents |
| EV-18 | Comprovació dels rols SQL | Dos rols propis de TaskFlow existents |
| EV-19 | Consulta de les taules SQL | Quatre taules visibles a taskflow_app |
| EV-20 | Revisió de l'estructura i les restriccions SQL | Correcta, amb aspectes pendents de validar |
| EV-21 | Consulta del nombre de registres | Deu registres identificats |

Els identificadors EV-01–EV-21 són referències internes de seguiment assignades a comprovacions realment efectuades.

No corresponen a identificadors de proves automatitzades.

### 10.2. Evidències disponibles

- Sortides reals de la terminal de Kali Linux.
- Captures de Visual Studio Code.
- Captures de GitHub Projects.
- Captures de les fites i etiquetes.
- Captures de les issues.
- Historial Git.
- Configuració del Ruleset.
- Pull Request #31.
- Resultats de les consultes PostgreSQL.

### 10.3. Evidències publicades i confirmades

- Issue #1: revisió inicial del repositori.
- Issue #2: configuració del repositori i GitFlow.
- Issue #3: documentació de l'abast i la traçabilitat.
- Commit `c8bdbc4`.
- Commit `7409e9d`.
- Pull Request #31.

La publicació dels comentaris de diagnòstic SQL proposats per a les issues #4 i #6 encara està pendent de confirmar.

### 10.4. Proves de l'aplicació

| Tipus de prova | Estat |
|---|---|
| Proves unitàries | No executades |
| Proves d'integració | No executades |
| Proves del contracte HTTP | No executades |
| Proves d'autenticació | No executades |
| Proves d'autorització | No executades |
| Proves defensives | No executades |
| Proves de fitxers | No executades |
| Proves del control criptogràfic | No executades |
| Cicles TDD | No iniciats |
| Circuit React–API–SQL | No verificat |
| Reproducció en una altra màquina Linux | No executada |

Les comprovacions de diagnòstic del repositori i PostgreSQL no substitueixen les proves funcionals ni de seguretat de l'aplicació.

## 11. Tasques pendents i bloquejos

### 11.1. Coordinació de l'equip

- [ ] Emma ha d'acceptar la invitació al repositori.
- [ ] Verificar l'accés d'Emma al projecte privat de GitHub Projects.
- [ ] Verificar la identitat Git d'Emma.
- [ ] Confirmar el repartiment de responsabilitats.
- [ ] Assignar les tretze issues previstes per a Emma.
- [ ] Convidar el professor.
- [ ] Verificar l'accés del professor.

### 11.2. GitFlow

- [ ] Revisar el contingut tècnic de la PR #31.
- [ ] Obtenir una aprovació real de l'altra integrant.
- [ ] Integrar TF-03 a develop.
- [ ] Completar els criteris d'acceptació de TF-03.
- [ ] Tancar TF-03.
- [ ] Completar els criteris pendents de TF-02.
- [ ] Tancar TF-02.

### 11.3. Bases de dades

- [ ] Revisar el model SQL existent.
- [ ] Confirmar l'origen de la configuració prèvia, si és possible.
- [ ] Confirmar que les dades existents són fictícies.
- [ ] Contrastar les taules amb el disseny de l'AA1.1.
- [ ] Revisar les restriccions i les relacions.
- [ ] Verificar els permisos efectius dels rols.
- [ ] Verificar l'aïllament entre les dues bases de dades.
- [ ] Preparar scripts SQL reproduïbles.
- [ ] Versionar la configuració necessària sense secrets.
- [ ] Adaptar els models i els DFD a R07.
- [ ] Registrar els resultats reals de les comprovacions.
- [ ] Completar TF-04 i TF-05.

### 11.4. Desenvolupament inicial

- [ ] Acordar les versions i dependències.
- [ ] Preparar l'estructura de Spring Boot.
- [ ] Preparar l'estructura de React.
- [ ] Acordar el contracte inicial de l'API.
- [ ] Connectar Spring Boot amb PostgreSQL.
- [ ] Integrar React amb l'API REST.
- [ ] Mostrar una dada persistent a React.
- [ ] Verificar el circuit React–API–SQL.
- [ ] Registrar les evidències.
- [ ] Completar TF-06.

### 11.5. Bloquejos i dependències

| Bloqueig o dependència | Impacte | Estat |
|---|---|---|
| Invitació d'Emma pendent | Assignació i revisió de PR | Pendent |
| PR #31 sense aprovació | Integració de la documentació | Pendent |
| Invitació del professor pendent | Accés a les evidències del projecte | Fora de termini |
| Model SQL pendent de validar | Compatibilitat del backend i la persistència | Pendent |
| Scripts SQL no identificats al repositori | Reproducció de les bases de dades | Pendent |
| Contracte de l'API no acordat | Integració frontend-backend | Pendent |
| Versions de les dependències no acordades | Preparació dels projectes | Pendent |
| Incidència de col·lació de les bases del sistema | Manteniment de PostgreSQL | Pendent, no impedeix les consultes actuals a TaskFlow |
| F1 fora del termini oficial | Desviació del calendari | En seguiment |

### 11.6. Coordinació entre chats

| Chat | Responsabilitat |
|---|---|
| Planificació i coordinació | Seguiment global, issues, fites, GitFlow, entregues i bloquejos |
| Bases de dades | PostgreSQL, model de dades, persistència i adaptació dels DFD |
| Backend | Spring Boot, API REST i lògica de negoci |
| Frontend | React, interfície i integració amb l'API |
| Seguretat | Controls de seguretat, permisos i criptografia |
| TDD i proves | Cicles TDD, proves funcionals i defensives |
| Documentació i avaluació | Documentació tècnica, reproducció i criteris d'avaluació |

El chat de planificació constitueix el punt central de coordinació.

Cada chat haurà de:

- Revisar l'estat actualitzat del repositori abans de començar.
- Reutilitzar les funcionalitats i configuracions existents.
- Respectar el model de dades i el contracte de l'API acordats.
- Evitar modificacions incompatibles.
- Coordinar els canvis amb les altres tasques.
- Registrar els fitxers creats, modificats i eliminats.
- Registrar les proves executades i els resultats reals.
- Proporcionar un resum tècnic al final de cada tasca.

La distribució de responsabilitats entre Gisela i Emma és provisional fins que ambdues integrants la confirmin.

Les contribucions s'hauran d'atribuir segons el treball realitzat.

## 12. Historial de canvis

| Data | Responsable | Canvi o comprovació | Evidència |
|---|---|---|---|
| 17/12/2026 | Gisela Esteve | Clonació i revisió inicial del repositori buit | Issue #1 |
| 17/12/2026 | Gisela Esteve | Configuració de la identitat Git | Terminal i issue #2 |
| 17/12/2026 | Gisela Esteve | Creació de GitHub Projects i configuració dels cinc estats | Captures de GitHub Projects |
| 17/12/2026 | Gisela Esteve | Creació dels quatre camps personalitzats | Configuració del projecte |
| 17/12/2026 | Gisela Esteve | Creació de les sis fites | GitHub Milestones |
| 17/12/2026 | Gisela Esteve | Creació de les onze etiquetes | GitHub Labels |
| 17/12/2026 | Gisela Esteve | Creació de les trenta issues | GitHub Issues |
| 17/12/2026 | Gisela Esteve | Registre d'evidències i tancament de TF-01 | Issue #1 |
| 17/12/2026 | Gisela Esteve | Creació del README.md i .gitignore | Commit c8bdbc4 |
| 17/12/2026 | Gisela Esteve | Publicació de main i develop | Historial Git i branques remotes |
| 17/12/2026 | Gisela Esteve | Creació del Ruleset de protecció | GitHub Rulesets |
| 17/12/2026 | Gisela Esteve | Registre de les evidències de GitFlow | Issue #2 |
| 17/12/2026 | Gisela Esteve | Creació de la branca de TF-03 | Historial Git |
| 17/12/2026 | Gisela Esteve | Creació i publicació dels documents d'abast i traçabilitat | Commit 7409e9d |
| 17/12/2026 | Gisela Esteve | Creació de la primera Pull Request | PR #31 |
| 17/12/2026 | Gisela Esteve | Registre d'evidències i canvi de TF-03 a En revisió | Issue #3 |
| 17/12/2026 | Gisela Esteve | Verificació de les eines de desenvolupament | Sortides de la terminal |
| 17/12/2026 | Gisela Esteve | Inici i verificació del servei PostgreSQL | Terminal de Kali Linux |
| 17/12/2026 | Gisela Esteve | Identificació de les dues bases de dades existents | Consultes SQL |
| 17/12/2026 | Gisela Esteve | Diagnòstic de la incidència de col·lació | Consulta pg_database |
| 17/12/2026 | Gisela Esteve | Revisió dels rols i les quatre taules existents | Consultes \du i \dt |
| 17/12/2026 | Gisela Esteve | Revisió de les columnes, claus i restriccions | Consultes \d+ |
| 17/12/2026 | Gisela Esteve | Verificació dels deu registres persistents | Consultes COUNT(*) |

L'historial recull les actuacions i comprovacions acreditades. No atribueix a Gisela ni a Emma la creació de les bases de dades o taules preexistents.

## 13. Normes obligatòries de continuïtat

- Treballar sempre sobre el repositori oficial actualitzat.
- Respectar el disseny de l'AA1.1 i els requisits R01–R07.
- Mantenir React, Spring Boot i PostgreSQL.
- Mantenir les dues bases de dades independents.
- No duplicar funcionalitats existents.
- No crear versions independents de TaskFlow.
- No modificar tecnologies, dependències, endpoints o estructures sense acord previ.
- Respectar la metodologia GitFlow.
- Coordinar la implementació amb els dos cicles TDD.
- No publicar credencials, tokens ni secrets.
- No inventar commits, proves, resultats, dates ni contribucions.
- Redactar la documentació del projecte en català.
- Explicar els procediments de treball en castellà.
- No redactar ni modificar `docs/decisions.md` mitjançant IA sota cap circumstància.
- No avançar a la fita següent fins que s'hagi revisat la fita activa.

## 14. Punt de continuació del projecte

La fita activa continua sent F1 — Preparació del projecte.

La següent actuació tècnica consisteix a iniciar la revisió de les bases de dades amb el chat responsable de PostgreSQL.

Aquest chat haurà de treballar sobre la configuració existent i coordinar les issues TF-04 i TF-05 abans de generar el backend o modificar el model SQL.

Paral·lelament, cal completar els accessos de les integrants i del professor, i obtenir la revisió de la PR #31.

No s'ha d'iniciar la implementació de les funcionalitats de F2 fins que la primera fita hagi estat revisada.

Aquest document reflecteix l'estat verificat del projecte a data de 17/12/2026 i s'haurà d'actualitzar després de cada avanç rellevant.
