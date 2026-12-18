# Abast del producte mínim viable (MVP)

## 1. Informació del projecte

- Projecte: TaskFlow.
- Activitat: AA1.2 — Desenvolupament segur de l'aplicació.
- Assignatura: Programació Segura.
- Centre: ENTI-UB.
- Grup: 10.
- Integrants: Gisela Esteve i Emma Rosendo.
- Issue relacionada: #3.
- Document de referència: TaskFlow_Memoria_AA1.pdf.

## 2. Objectiu del MVP

TaskFlow és una aplicació web orientada a estudiants i petits equips de treball que permet centralitzar la gestió de projectes, tasques, comentaris i documents.

L'objectiu de l'AA1.2 és implementar una primera versió funcional i segura de l'aplicació a partir del disseny elaborat a l'AA1.1.

Es mantenen els requisits R01–R07, els tres perfils d'usuari, els casos d'ús originals i els requisits de seguretat RS01–RS05.

La versió final haurà de permetre executar els recorreguts principals en un entorn Linux local i acreditar-ne el funcionament mitjançant proves reproduïbles.

## 3. Perfils d'usuari

### Administrador

Responsable de la gestió dels comptes i dels perfils dels usuaris.

- Gestionar comptes d'usuari.
- Gestionar els perfils assignats.
- Executar les operacions administratives autoritzades.

El perfil administrador no implica automàticament l'accés als documents de tots els projectes.

### Gestor

Responsable de l'organització i el seguiment dels projectes que gestiona.

- Crear projectes.
- Incorporar membres als projectes.
- Crear i assignar tasques.
- Establir dates límit.
- Consultar les tasques, els comentaris i els documents autoritzats.
- Revisar les tasques.
- Completar les tasques o retornar-les a En procés.
- Eliminar documents dels projectes que gestiona segons els permisos establerts.

### Membre

Participant dels projectes als quals pertany.

- Consultar els projectes i les tasques autoritzades.
- Actualitzar l'estat de les tasques que té assignades.
- Afegir comentaris.
- Carregar i descarregar documents autoritzats.
- Eliminar els documents que ha carregat, sempre que disposi del permís corresponent.

## 4. Requisits funcionals

| ID | Prioritat AA1.1 | Requisit |
|---|---|---|
| R01 | Alta | Gestió de comptes, inici i tancament de sessió i tres perfils amb responsabilitats diferenciades. |
| R02 | Alta | Gestió de projectes, membres i tasques amb responsable, termini i flux d'estats definit. |
| R03 | Alta | Consulta de recursos autoritzats i comentaris de text amb autor i data. |
| R04 | Mitjana | Càrrega, consulta, descàrrega i eliminació autoritzada de documents vinculats a les tasques. |
| R05 | Alta | Interfície web React per als formularis, les consultes i les accions dels tres perfils. |
| R06 | Alta | API REST amb Java i Spring Boot per a la lògica de negoci, els permisos, la validació i la persistència. |
| R07 | Alta | Persistència SQL de les dades de negoci, registre intern en una base independent i volum persistent per als fitxers. |

Es mantenen les prioritats originals de l'AA1.1 com a referència del disseny.

Tot i que R04 tenia prioritat mitjana a l'AA1.1, la càrrega i la descàrrega segura de fitxers són obligatòries per superar l'AA1.2. Per tant, aquestes operacions tenen prioritat crítica durant la implementació.

## 5. Flux d'estats de les tasques

Les tasques mantenen els quatre estats definits a l'AA1.1:

Pendent → En procés → En revisió → Completada

El gestor també pot retornar una tasca En revisió a En procés.

| Estat inicial | Estat final | Actor autoritzat |
|---|---|---|
| Pendent | En procés | Membre assignat |
| En procés | En revisió | Membre assignat |
| En revisió | Completada | Gestor autoritzat |
| En revisió | En procés | Gestor autoritzat |

El servidor haurà de validar la identitat de l'usuari, el seu perfil, els permisos sobre la tasca i la validesa de la transició.

No es permetran transicions que no estiguin previstes en el flux original.

## 6. Casos d'ús prioritaris

### CU01 — Creació i organització d'un projecte

**Actor:** Gestor.

**Flux principal:**

1. Iniciar sessió.
2. Crear un projecte.
3. Incorporar membres.
4. Crear tasques.
5. Assignar les tasques amb responsable i data límit.

**Resultat esperat:** el projecte i les tasques queden desats de manera persistent i disponibles per als membres autoritzats.

**Requisits:** R01, R02, R05, R06 i R07.

### CU02 — Execució d'una tasca assignada

**Actor:** Membre.

**Flux principal:**

1. Iniciar sessió.
2. Consultar una tasca assignada.
3. Actualitzar-ne l'estat segons les transicions permeses.
4. Escriure un comentari.
5. Adjuntar un document.

**Resultat esperat:** l'estat, el comentari i el document queden associats a la tasca corresponent.

**Requisits:** R01–R07.

### CU03 — Revisió d'una tasca

**Actor:** Gestor.

**Flux principal:**

1. Consultar les tasques En revisió.
2. Revisar els comentaris.
3. Consultar els documents autoritzats.
4. Completar la tasca o retornar-la a En procés.

**Resultat esperat:** el nou estat queda desat i és visible per als participants autoritzats del projecte.

**Requisits:** R01–R07.

### Acció complementària de l'administrador

Per complir l'exigència de l'AA1.2 de demostrar una acció pròpia de cadascun dels tres perfils, es proposa verificar la desactivació autoritzada d'un compte fictici, aprofitant el camp `accounts.active` del model SQL de referència. Aquesta concreció resta subjecta a la validació de l'equip.

**Actor:** Administrador.

**Flux previst:**

1. Iniciar sessió amb un compte administrador actiu.
2. Consultar els comptes autoritzats.
3. Desactivar un compte fictici de prova diferent del compte administrador i dels comptes necessaris per als recorreguts principals.
4. Comprovar que el canvi queda desat i que el compte desactivat no pot iniciar una sessió nova.
5. Tancar sessió.

**Resultat esperat:** només el perfil autoritzat pot executar l'operació; un perfil no autoritzat és rebutjat sense modificar les dades. Cal acordar amb el backend el tractament de les sessions ja obertes dels comptes desactivats.

**Requisits:** R01, R05, R06 i R07.

Aquesta comprovació complementa els casos d'ús originals sense substituir-los ni modificar-ne els identificadors.

## 7. Arquitectura del MVP

L'arquitectura manté les tecnologies principals seleccionades a l'AA1.1.

| Component | Tecnologia |
|---|---|
| Interfície web | React |
| Backend i API REST | Java i Spring Boot |
| Autenticació i autorització | HttpSession, controls explícits i BCrypt |
| Persistència | JdbcTemplate amb consultes parametritzades i PostgreSQL |
| Fitxers | Volum persistent local |
| Control de versions | Git i GitHub |
| Entorn de treball | Kali Linux i Visual Studio Code |

Les versions concretes es verificaran durant la preparació de l'entorn i es documentaran al README.

React es comunicarà exclusivament amb l'API REST. No accedirà directament a les bases de dades ni al directori de fitxers.

### 7.1. Adaptació de R07

L'AA1.2 exigeix separar les dades de negoci del registre intern del servidor.

**taskflow_app**

Base de dades destinada a:

- Comptes i perfils.
- Projectes i membres.
- Tasques i estats.
- Comentaris.
- Metadades dels documents.

**taskflow_audit**

Base de dades independent destinada al registre intern dels esdeveniments del servidor.

Es registraran, com a mínim:

- Inicis de sessió fallits.
- Canvis d'estat de les tasques.
- Eliminacions de documents, d’acord amb RS02.

Cada esdeveniment inclourà la data i l'hora, l'acció, el resultat i l'identificador de la petició, així com els identificadors de l'actor i del recurs quan siguin aplicables.

Les dues bases utilitzaran credencials diferenciades i permisos mínims. El compte de l'aplicació no haurà de poder consultar la base interna.

No es desaran contrasenyes, tokens ni cossos de peticions al registre intern.

L'adaptació dels models de dades i dels DFD es gestionarà mitjançant la issue #5.

## 8. Requisits de seguretat

| ID | Requisit |
|---|---|
| RS01 | Autorització dels accessos als projectes, les tasques i els documents. |
| RS02 | Traçabilitat dels canvis d'estat i de les eliminacions de documents. |
| RS03 | Validació dels fitxers i aplicació de límits de mida i quantitat. |
| RS04 | Protecció de les contrasenyes, les sessions i les comunicacions. |
| RS05 | Limitació de peticions i control de la disponibilitat del servidor. |

Es prioritzaran els controls associats a les amenaces AM06, AM07 i AM10.

Addicionalment, l'AA1.2 requereix consultes parametritzades, protecció de contrasenyes amb una funció específica i un control criptogràfic aplicat a una dada de negoci.

La selecció del control criptogràfic es gestionarà mitjançant la issue #19.

## 9. Priorització del desenvolupament

| Fita | Abast prioritari |
|---|---|
| F1 | Preparació del repositori, arquitectura inicial, dues bases de dades i circuit React–API–SQL. |
| F2 | Autenticació, tres perfils, projectes, tasques, consultes, permisos i primer cicle TDD. |
| F3 | Documents adjunts, recorreguts complets, registre intern i selecció del control criptogràfic. |
| F4 | Control criptogràfic, segon cicle TDD, proves defensives i documentació. |
| F5 | Preparació de la build, reproducció independent i release. |
| F6 | Lliurament final al campus. |

## 10. Funcionalitats fora de l'abast

Es mantenen les exclusions definides a l'AA1.1:

- Xat en temps real.
- Notificacions per correu electrònic.
- Integracions amb aplicacions externes.
- Estadístiques avançades.
- Desplegament en un servidor públic de producció.

No s'incorporaran funcionalitats addicionals que comprometin el compliment dels requisits principals.

## 11. Criteris de validació del MVP

El MVP es considerarà verificat quan:

- [ ] Els tres perfils disposin d'un recorregut funcional autoritzat.
- [ ] Els casos d'ús CU01, CU02 i CU03 es puguin executar.
- [ ] El servidor validi els permisos i les transicions d'estat.
- [ ] La càrrega i la descàrrega de documents siguin segures.
- [ ] Les dues bases de dades siguin independents.
- [ ] El registre intern sigui traçable.
- [ ] El control criptogràfic disposi de proves.
- [ ] Els dos cicles TDD estiguin acreditats.
- [ ] La versió final sigui reproduïble en una altra màquina Linux.

### 11.1. Criteris d'acceptació previstos per requisit

Els criteris següents complementen la validació global. Cal contrastar-los amb les issues corresponents i concretar les respostes HTTP quan s'acordi el contracte de l'API.

| Requisit | Criteri d'acceptació |
|---|---|
| R01 | Els tres perfils ficticis actius poden iniciar i tancar sessió localment. Les credencials incorrectes i els comptes inactius no permeten iniciar sessió. L'acció administrativa acordada només és accessible al perfil autoritzat. |
| R02 | El gestor crea un projecte, incorpora membres i crea tasques amb descripció, responsable i termini. El membre assignat i el gestor autoritzat poden executar les transicions previstes; les altres es rebutgen sense alterar l'estat. |
| R03 | Les consultes només retornen recursos autoritzats. Els comentaris queden associats a la tasca amb autor i data. |
| R04 | Els fitxers vàlids es poden carregar i descarregar amb permís; el servidor valida format, mida i quantitat, assigna un nom intern i rebutja els fitxers no vàlids. Les descàrregues i eliminacions no autoritzades es rebutgen. |
| R05 | Els tres perfils poden executar els recorreguts previstos des de React, inclosos comentaris i documents, exclusivament mitjançant l'API. |
| R06 | L'API aplica validació i autorització per identitat, perfil i recurs; les entrades o operacions no vàlides es rebutgen segons el contracte acordat i sense canvis de negoci indeguts. |
| R07 | Les dades de negoci persisteixen a `taskflow_app`, els esdeveniments previstos a `taskflow_audit` i els fitxers al volum local. Es verifica que el compte SQL de l'aplicació no pot llegir la base interna i que els registres contenen els camps obligatoris sense secrets ni cossos de peticions. |

Aquests criteris són resultats esperats, no proves executades. La correspondència amb el model SQL, inclosa la descripció de les tasques, es revisarà a TF-05.

## 12. Estat de verificació

Aquest document defineix l'abast previst del desenvolupament.

La inclusió d'una funcionalitat o d'un control en aquest document no implica que estigui implementat ni verificat.

Els resultats reals, les proves executades i les evidències s'incorporaran durant les fites corresponents.

## 13. Documents de referència

- AA1.1 — TaskFlow_Memoria_AA1.pdf, apartats 1, 2 i 6.
- AA1.1 — TaskFlow_DFD_N0_N1_N2.drawio.
- AA1.2 — Desenvolupament segur de l'aplicació.
- GitHub Issues — Grup10-TaskFlow.

## Annex — Correspondència amb el model SQL de referència

| Magatzem | Persistència física de referència |
|---|---|
| D1 | `taskflow_app.accounts` |
| D2 | `taskflow_app.projects`, `taskflow_app.project_members` |
| D3 | `taskflow_app.tasks` |
| D4 | `taskflow_app.comments` |
| D5 | `taskflow_app.files` |
| D6 | Volum persistent local, fora de SQL |
| D7 | `taskflow_audit.audit_events` |

Referència actual: TaskFlow_AA1.2_Codi(2).zip (18/12/2026). Els identificadors SQL són `bigint`; els perfils físics són `ADMIN`, `MANAGER`, `MEMBER`. Els estats són `PENDENT`, `EN_PROCES`, `EN_REVISIO`, `COMPLETADA`. Aquestes equivalències no modifiquen el contracte HTTP. La representació dels identificadors a Java i JavaScript resta pendent de coordinació.

Les transicions i els permisos funcionals dels apartats 3 i 5 es mantenen. El backend verifica la pertinença del responsable al projecte, el perfil, el compte actiu i l'autorització. L'esquema del ZIP no inclou la FK composta anterior. La integració, la selecció i verificació formal del control criptogràfic (#19) i les proves reals resten pendents. El candidat ZIP inclou HMAC, però no n'acredita la verificació.
