# Ús d'IA agèntica

TaskFlow parteix d'un candidat de codi i documentació generat amb IA. L'equip manté la revisió, la integració i les comprovacions reals. `docs/decisions.md` ha de ser d'autoria humana.

## Registre — 18/12/2026

- Eina: ChatGPT amb connexió a GitHub.
- Tasques relacionades: TF-03, TF-04, TF-05.
- Prompt literal de l'usuària: «ya esta conectado, quiero que borres todo lo que no tenga relacion con el zip que te he pasado. porque ese es el proyecto bueno».
- Proposta executada: prendre `TaskFlow_AA1.2_Codi(2).zip` com a referència, revisar les branques existents i substituir els esquemes SQL i els DFD obsolets. Conservar les issues, les fites, les etiquetes i l'historial.
- Verificació: comparació del contingut recuperat de GitHub amb el ZIP; coincidència dels tres fitxers SQL, la traçabilitat, el model de dades i els dos DFD.
- Referències: TF-03 `eb4d7ea`, TF-04 `7c07f68`, TF-05 `76f73a0`.
- Límit: no s'han executat proves SQL, HTTP ni d'integració en aquesta operació; la revisió humana resta pendent. Les proves antigues retirades s'hauran de substituir per proves defensives compatibles amb l'esquema actual.

## Registre — preparació de F1 (18/12/2026)

- Eina: ChatGPT amb GitHub i entorn Linux de revisió.
- Prompt literal: «vale haz la entrega del dia 11».
- Proposta executada: integrar les branques existents per issues, afegir Docker Compose i una pantalla React que consulta una dada fictícia via Spring Boot i JDBC. El controlador temporal de F1 utilitza el model i dependències del ZIP i no dona accés a recursos reals.
- Canvis: PR #31 (MVP), #34 (PostgreSQL), #32 (DFD), #33 (circuit). El registre d'evidències és `evidencies/f1-revisio-2026-12-18.md`.
- Verificació: sintaxi Bash, XML i JSON correctes; `npm ci --offline` no completat per falta de memòria cau. No s'han executat les proves funcionals: manca Java 25, Maven, Docker i PostgreSQL en aquest entorn.
- Límit: cal validar el circuit des de Kali amb Visual Studio Code, comprovar els permisos i guardar la captura. L'equip ha de revisar les aportacions i completar les tasques humanes; no s'han inventat resultats ni dates de lliurament anteriors.

## F2 — 18/12/2026

El registre complet del prompt i les propostes d'IA de la segona fita es troba a [registre-f2.md](registre-f2.md). PR #36, #37 i #35. Les verificacions reals de Kali s'ajornen per indicació de l'equip; els criteris no demostrats es mantenen pendents.

## F3 — 21/12/2026
Prompt real: «vale vamos» (continuació després d'integrar F2 i acordar preparar F3). ChatGPT adapta el ZIP, conserva controls d'identitat i CSRF de F2, prepara fitxers, auditoria, permisos mínims i proves. Proposa límit de 10 fitxers/tasca, marcador provisional PENDENT_F4 i HMAC a valorar per l'equip. Resultats reals de F3 pendents; no es fabrica cap acord ni evidència.

Seguiment F3: Gisela aporta captures reals de permisos, API F3, regressió F2/TDD i JUnit, i recorreguts React. L'assistent registra les 16 captures originals i resultats observats. No es declara verificat npm build/audit F3 ni error React sense evidència.

Seguiment final de proves F3 (21/12/2026): prompt literal de Gisela «lo quiero hacer en visual studio code». L'assistent indica com arrencar l'entorn i executar npm audit/build i la prova de fitxer buit. Gisela aporta les captures originals 17 (0 vulnerabilitats detectades, build correcte) i 18 (Dades no vàlides). L'assistent actualitza la documentació i prepara la revisió. No es modifica el registre de decisions humanes.


## F4 — 21/12/2026: preparació Red

- Prompt literal: «vale pues vamos» (inici F4).
- Eina: ChatGPT amb GitHub i entorn Linux de revisió.
- Proposta: prova HTTP sobre un TXT fictici alterat mantenint la mida; control positiu, restauració i eliminació. HMAC encara no implementat per preservar el cicle TDD.
- Verificació: sintaxi Python correcta; execució real a Kali pendent. No s'ha modificat `docs/decisions.md`.


## F4 — 21/12/2026: Red observat i preparació Green

- Entrada real: captura de Gisela amb el resultat Red del commit `ded1f9d` (sense prompt textual addicional).
- ChatGPT implementa el control acordat i proposa proves JUnit de vector conegut, bytes alterats, etiqueta/clau errònies i llegat. Conserva la prova HTTP inicial.
- Verificació aïllada JCA amb JDK 21 correcta; Maven/Java 25 i Green HTTP pendents de Kali. No es modifica el registre humà de decisions.


## F4 — 21/12/2026: Green observat i refactor

- Entrada real: dues captures de Gisela (sense text addicional). Commit `3ca44a8`, Green HTTP i Maven 8/8 correctes.
- ChatGPT registra els resultats i separa lectura/verificació de la construcció de resposta HTTP sense canviar la prova. Regressions pendents d'execució a Kali.
- No es modifica el registre humà de decisions.


## F4 — 21/12/2026: regressions després del refactor

- Entrada real: sis captures de Gisela sense text addicional, commit `a372d8b`.
- Resultats observats: Green HMAC, HTTP TDD inicial, F2 i F3 completades, Maven 8/8. ChatGPT documenta els resultats i prepara la PR per revisió humana. Les captures noves no s'adjunten al repositori en aquest canvi.
- Revisió del diff i exclusions de secrets; no és auditoria exhaustiva de l'historial. No es modifica el registre humà de decisions.


## F4 — 21/12/2026: TF-23/24

- Prompt literal: «vamos» (continuació després de validar refactor i regressions).
- ChatGPT contrasta R01–R07 amb develop i candidata F4, prepara correcció de la descàrrega React i prova de persistència en dues fases. Sintaxi Python i comprovació aïllada Node amb simulacions correctes; execució real a Kali pendent. RS05 es registra com a mancança no verificada. No es modifica el registre humà de decisions.


## F4 — 21/12/2026: persistència i preparació UI

- Entrada real: tres captures de Gisela (sense prompt textual addicional) de prepara i verifica a `811bed3`. Les dues fases han passat; captura del reinici encara pendent.
- ChatGPT registra el resultat i prepara l'alteració/restauració exclusiva de la fixture per comprovar el missatge React. Sintaxi Python correcta, execució real pendent. No es publica cap captura nova ni es modifica el registre humà de decisions.


## F4 — 21/12/2026: UI observada i RS05

- Entrada real: tres captures de Gisela sense text addicional; descàrrega original 47 bytes, missatge d'integritat i descàrrega posterior 47 bytes. Build/audit no aportats.
- ChatGPT implementa limitació local compartida i proposa llindars 300/10 s i 20/30 s; limita l'abast al laboratori. Harness JDK 21 i sintaxi Python correctes, proves HTTP/Maven pendents de Kali. No es modifica el registre humà de decisions.


## F4 — 21/12/2026: RS05 observat

- Entrada real: dues captures de Gisela sense text addicional; 429 amb Retry-After 30 s i recuperació, Maven 12/12. SHA no visible a les captures.
- ChatGPT registra el resultat i indica repetir regressions, build i persistència amb evidència del reinici; no s'afirma saturació general HTTP. No es modifica el registre humà de decisions.


## F4 — 21/12/2026: verificació final TF-23/24

- Entrada real: vuit captures de Gisela, sense text addicional. `56c13b9`: npm audit/build, reinici PostgreSQL, persistència, HMAC, TDD HTTP, regressions F2/F3 i Maven 12/12 correctes.
- ChatGPT registra evidències textuals i prepara PR #43 per revisió; no publica captures noves ni modifica `docs/decisions.md`. La reproducció independent es manté pendent.

## F4 — 21/12/2026: TF-25/26
- Petició resumida: continuar amb la documentació i la revisió dels criteris després de les regressions finals F4.
- ChatGPT consulta enunciat AA1.2, issues #25–30, documents de la candidata f35026e i revisions GitHub reals. Prepara README, API, model, explicació DFD, traçabilitat, registre de riscos, estat i matriu de vint indicadors. No canvia codi ni executa noves proves Kali.
- Verificació: contrast amb evidències de 56c13b9, revisió de resultats i revisions anteriors del compte erosnij. No hi ha aprovació #42/#43, ni prova de segon Linux, ni release final, ni registre de decisions humanes en la candidata. 
- Les captures originals d'IA/historial i de F4 resten pendents de selecció, revisió de secrets i autorització de publicació. No es creen evidències artificials. No es crea ni edita docs/decisions.md.

- Publicació autoritzada de la documentació tècnica i el resum d'IA; s'exclouen captures privades, secrets i l'historial complet.

## Registre dels prompts i metodologia d'IA — 26/12/2026

L'equip ha completat el [registre de l'ús d'IA agèntica](registre-us-ia.pdf) (17 pàgines), amb els vuit prompts originals P01–P08, els objectius, resums de les respostes de la IA, implementació, resultats i validació humana. Inclou vuit captures originals de les converses de ChatGPT, una per àmbit, amb fragments del prompt i de la resposta; no és una exportació íntegra de tot l'historial.

- Planificació i GitHub, disseny i seguretat, bases de dades, TDD, backend, frontend, criptografia i integració/release.
- [Índex de les 40 captures tècniques de F4](../evidencies/f4-captures/INDEX_CAPTURES.md): originals dels dies 21 i 22/12/2026, recuperats i organitzats sense modificar-ne els bytes.
- [Evidència RED del segon TDD](../evidencies/f4-captures/01-tdd/03-red-ded1f9d.webp), [GREEN](../evidencies/f4-captures/01-tdd/04-green-3ca44a8.webp) i [refactor](../evidencies/f4-captures/01-tdd/06-refactor-a372d8b.webp). L'enllaç RED complementa l'observació pendent de referència del P04 al PDF.
- L'equip ha autoritzat la incorporació del PDF i les captures al repositori el 26/12/2026. Es mantenen diferenciats els resums, les evidències observades i les tasques pendents; no s'han executat noves proves ni acreditat la reproducció independent.

TF-25/26: aportació documental pendent de revisió humana a la nova PR; no s'ha creat ni modificat `docs/decisions.md`.
