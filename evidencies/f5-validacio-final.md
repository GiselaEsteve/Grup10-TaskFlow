# Validació independent de la build candidata — TF-28

**Projecte:** TaskFlow · AA1.2 · Grup 10 · ENTI-UB  
**Data:** 30/12/2026  
**Responsable de la build:** Emma Rosendo (`erosnij`)  
**Responsable de les proves independents:** Gisela Esteve (`GiselaEsteve`)

## 1. Objectiu i abast

Verificar els artefactes distribuïts per Emma a la [PR #48](https://github.com/GiselaEsteve/Grup10-TaskFlow/pull/48) i reconstruir la candidata en un altre entorn Linux sense substituir els originals. Les integrants confirmen que han emprat dues màquines diferents. Aquesta confirmació és declarativa: el nom d'usuari que apareix a les captures no constitueix per si sol una prova d'identitat de màquina.

La validació anterior, recollida a [f5-validacio-independent.md](f5-validacio-independent.md), era anticipada i no verificava el paquet distribuït per Emma. Aquesta execució complementa aquella evidència. No és encara una release publicada i no acredita la integració de la TF-26.

## 2. Identificació i integritat de la candidata

| Element | Valor observat |
| --- | --- |
| Branca | `features/tf-27-build-artefactes` |
| Commit d'artefactes | `24fde974297586dc15b0097327da4f320ce42232` |
| Commit font de la build d'Emma | `fc8e091efdecde879c8a1da07673f5f0ae0326c6` |
| Clon de validació | `~/taskflow-validacio-tf27` |
| JAR | `build/taskflow-1.0.0-aa1.2.jar` |
| Frontend | `build/frontend.tar.gz` |

S'ha clonat la branca d'Emma i s'ha comprovat `git status --short --branch`, el commit i `sha256sum -c SHA256SUMS`. Els tres fitxers del manifest distribuït han retornat `OK`:

| Fitxer | SHA-256 distribuït |
| --- | --- |
| `taskflow-1.0.0-aa1.2.jar` | `628c7ad46b6aed1d345b20546af5be206c5523a04171f353d75394d5e61e78eb` |
| `frontend.tar.gz` | `0092acd250a1abd78d67253cc1647de68c2bd4c1daf06099bff5469a1c65c66b` |
| `BUILD_SOURCE.txt` | `cacfc1e58b435ce15e7a47eaea759a5f4b552b78563d854ded419d9f1fa755da` |

Evidència: [01](f5-final-captures/01-clon-hashes.webp).

## 3. Preparació independent i execució del JAR original

S'ha aturat el contenidor del laboratori anterior sense eliminar-ne el volum. S'ha executat `scripts/setup-env.sh` al clon nou, creat un volum PostgreSQL independent i iniciat el servei `db`. Durant la inicialització, `pg_isready` ha retornat temporalment `no response` i la primera consulta ha fallat mentre PostgreSQL s'aturava en el seu procés d'inicialització. En repetir la consulta, s'ha observat `accepting connections` i les bases `taskflow_app` i `taskflow_audit` (2 files). No s'ha reinicialitzat el volum ni s'han publicat secrets.

Des de l'arrel del clon, amb `.env` carregat i `TASKFLOW_FILES="$PWD/storage"`, s'ha executat `java -jar build/taskflow-1.0.0-aa1.2.jar`. Spring Boot ha arrencat al port 3001 amb la interfície estàtica integrada. Firefox ha mostrat la pantalla d'inici de sessió sense Vite separat. La consulta SQL ha mostrat quatre comptes ficticis actius: `admin`, `gestora`, `membre` i `membre2`.

Evidències: [02](f5-final-captures/02-preparacio-db.webp), [03](f5-final-captures/03-dues-bases.webp), [04](f5-final-captures/04-jar-original.webp), [05](f5-final-captures/05-interficie-login.webp), [06](f5-final-captures/06-comptes.webp).

## 4. Proves sobre els artefactes originals

| Prova | Resultat real | Evidències |
| --- | --- | --- |
| `proves-f2.py` | Recorreguts HTTP completats; autenticació, permisos, comptes, projectes, tasques, comentaris i transicions; denegacions esperades 401/403. | [07](f5-final-captures/07-f2.webp) |
| `proves-f3.py` | Metadades, permisos, fitxers, límits i auditoria verificats; accés directe a storage 404; validacions 400/413; eliminació i descàrrega segons autorització. | [08](f5-final-captures/08-f3-a.webp), [09](f5-final-captures/09-f3-b.webp) |
| `proves-tdd-http.py` i `proves-tdd-hmac.py` | PATCH sense sessió 401; document original 200, alterat 409, restaurat 200; eliminació de fixture 200. | [10](f5-final-captures/10-tdd-hmac.webp) |
| `proves-persistencia-f4.py prepara` | Fixture de negoci i fitxer verificats abans del reinici; dos esdeveniments d'auditoria identificats. | [11](f5-final-captures/11-persistencia-prepara.webp) |
| Reinici i `proves-persistencia-f4.py verifica` | PostgreSQL i JAR original reiniciats sense eliminar volum ni modificar `.env`; projecte, pertinença, tasca, termini, estat, comentari, metadades, bytes i esdeveniments conservats. | [12](f5-final-captures/12-persistencia-verifica.webp), [13](f5-final-captures/13-jar-reinici.webp) |
| `proves-rs05.py` amb procés acabat d'arrencar | 20 peticions fictícies sense CSRF: 403; petició 21: 429, Retry-After 30 s; altres peticions 200; recuperació després de la finestra. No és una prova de resistència DDoS ni de tots els límits globals. | [14](f5-final-captures/14-jar-rs05.webp), [15](f5-final-captures/15-rs05.webp) |

## 5. Contrast visual

En la primera captura del formulari s'observa el missatge `No tens permís`; no acredita específicament el rebuig de contrasenya incorrecta en una sessió nova. Una sessió anterior al reinici podria explicar-ho, però no s'ha verificat la causa. El rebuig HTTP 401 de credencials incorrectes sí que consta a les proves F2. La comprovació visual específica del missatge de credencials incorrectes en una sessió nova resta pendent.

El login correcte com a `gestora` permet consultar els projectes creats per les proves. S'ha obert la fixture `Persistencia F4 1796859e7f40` i s'han observat la tasca en procés, el termini, el comentari i `persistencia.txt`. Firefox mostra la descàrrega completada del fitxer, 47 bytes. No s'ha inferit la integritat dels bytes únicament a partir de la captura: aquesta ha estat comprovada pel script de persistència.

Evidències: [16](f5-final-captures/16-login-rebutjat.webp), [17](f5-final-captures/17-projectes.webp), [18](f5-final-captures/18-tasca-persistent.webp), [19](f5-final-captures/19-descarrega.webp).

## 6. Reconstrucció independent

Amb l'arbre Git net s'ha executat `bash scripts/build-release.sh --verify` a partir de `24fde974297586dc15b0097327da4f320ce42232`. Entorn observat: Kali Linux, OpenJDK 25.0.5.1, Maven 3.9.16, Node v24.22.2, npm 12.2.2 i Vite 8.4.4. npm audit no ha detectat vulnerabilitats en les dependències auditades; no és una garantia d'absència de vulnerabilitats del sistema.

| Classe de proves | Proves | Fallades | Errors | Omeses |
| --- | ---: | ---: | ---: | ---: |
| RulesTest | 3 | 0 | 0 | 0 |
| DocumentIntegrityTest | 5 | 0 | 0 | 0 |
| RequestBudgetTest | 4 | 0 | 0 | 0 |
| **Total** | **12** | **0** | **0** | **0** |

Maven ha finalitzat amb `BUILD SUCCESS`. El JAR reconstruït conté `BOOT-INF/classes/static/index.html`. Els outputs s'han generat a `build/reproduccio/`, sense substituir els artefactes originals. En tornar a executar `sha256sum -c SHA256SUMS` a `build/` i `build/reproduccio/`, els dos manifests han retornat tres `OK` cadascun. El primer identifica `fc8e091...` i el segon `24fde97...`; els commits difereixen perquè el segon incorpora els quatre fitxers distribuïts. L'estat Git final no mostra modificacions. No s'afirma reproducibilitat binària byte a byte; s'ha verificat la reconstrucció i la integritat de cada conjunt. L'execució funcional documentada en aquest informe correspon al JAR original d'Emma, no al JAR reconstruït.

Evidències: [20](f5-final-captures/20-reconstruccio-frontend.webp), [21](f5-final-captures/21-reconstruccio-maven.webp), [22](f5-final-captures/22-verificacio-final.webp).

## 7. Resultat i passos pendents

La candidata distribuïda d'Emma ha superat les comprovacions tècniques observades en el clon net de Gisela. La reconstrucció independent ha finalitzat correctament. La incidència temporal d'arrencada de PostgreSQL s'ha resolt esperant la inicialització. No s'ha detectat una necessitat de modificar el codi en les proves executades. L'índex de captures recull els originals sense generar evidències artificials.

Abans de declarar el lliurament final: revisió humana de PR #48 i integració després d'autorització; documentació i tancament de TF-27/28 quan s'hagin revisat les evidències; completar i revisar TF-26; comprovar la candidata final abans de publicar l'etiqueta i la release de TF-29. No s'ha publicat cap release ni s'ha tancat cap issue en preparar aquest informe.

Referències: [TF-27](https://github.com/GiselaEsteve/Grup10-TaskFlow/issues/27), [TF-28](https://github.com/GiselaEsteve/Grup10-TaskFlow/issues/28), [PR #48](https://github.com/GiselaEsteve/Grup10-TaskFlow/pull/48), [README](../README.md), [índex de captures](f5-final-captures/INDEX_CAPTURES.md).
