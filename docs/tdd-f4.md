# TF-22 — Segon cicle TDD: integritat dels documents

Data de preparació: 21/12/2026. Relació: TF-21, TF-22 i proposta TF-19.

## Red

La propietat és que un usuari autoritzat no rebi bytes d'un document manipulats després de la pujada. El control positiu verifica una descàrrega normal (HTTP 200 i bytes exactes). La prova crea dades fictícies i altera només el seu propi TXT al directori privat, mantenint la mida. Espera HTTP 409 amb un error genèric, sense lliurar el document. Restaura els bytes originals en un bloc finally, comprova la descàrrega i elimina el document fictici. El projecte de prova es conserva.

Execució des de l'arrel del repositori local, amb PostgreSQL i backend en marxa:

```bash
git rev-parse --short HEAD
set -a
source .env
set +a
python3 scripts/proves-tdd-hmac.py
```

- Resultat previst abans d'implementar: HTTP 200 amb bytes alterats, error RED i codi de sortida no zero.
- Resultat real (21/12/2026, captura aportada per Gisela): commit `ded1f9d`; login i preparació correctes, pujada HTTP 201, descàrrega original HTTP 200, descàrrega alterada HTTP 200 (esperat 409), restauració HTTP 200, eliminació HTTP 200. `AssertionError: RED: el servidor lliura bytes alterats sense detectar-los`. Red confirmat abans del canvi.

## Green i Refactor

Canvi preparat després de Red: classe `DocumentIntegrity`, HMAC-SHA-256 amb Java JCA, clau de 32 bytes codificada en 64 caràcters hexadecimals a `TASKFLOW_HMAC_KEY` (ja generada per setup-env.sh), comparació `MessageDigest.isEqual`, verificació abans de lliurar els mateixos bytes. No s'ha modificat la prova Red. Fitxers antics amb `PENDENT_F4` es rebutgen amb HTTP 409; no es signen retroactivament. Cal tornar a pujar els documents ficticis si escau. Clau absent o incorrectament formada impedeix l'arrencada; no s'ha de canviar la clau si hi ha documents autenticats.

Verificació local aïllada: compilació amb el mòdul JDK 21 i execució d'un harness JCA amb vector contrastat amb Python, document vàlid, alteració, llegat, clau incorrecta i absent; totes les comprovacions han passat. S'afegeixen cinc proves JUnit, pendents d'execució amb Maven i Java 25 a Kali. Green HTTP, regressions i revisió/refactor pendents de resultat real. No es declara completat el cicle.


### Green real — 21/12/2026

Captures de Kali aportades per Gisela, commit `3ca44a8`: HTTP 200 document original, HTTP 409 document fictici alterat, HTTP 200 després de restaurar, missatge `GREEN: alteració rebutjada amb HTTP 409 i error genèric`, eliminació HTTP 200. Maven: RulesTest 3 i DocumentIntegrityTest 5; total 8, 0 errors, 0 fallades, 0 omissions, BUILD SUCCESS. Es registra el resultat observat, sense atribuir-lo al refactor posterior.

### Refactor i regressió

Extracció de la lectura acotada i verificació criptogràfica a `readVerifiedDocument`: el controlador autoritza l'actor, demana bytes verificats i construeix la resposta; no canvien l'ordre de controls, el límit, l'etiqueta ni el contracte HTTP. Es conserva la prova original. La revisió estàtica no substitueix execució.

Amb backend reiniciat al commit de refactor i `.env` carregat, repetir:

```bash
python3 scripts/proves-tdd-hmac.py
python3 scripts/proves-tdd-http.py
python3 scripts/proves-f2.py
python3 scripts/proves-f3.py
mvn -B -f backend/pom.xml test
```

Resultat real del refactor i regressions (21/12/2026, sis captures aportades per Gisela): commit `a372d8b`. TDD HMAC: HTTP 200 originals, HTTP 409 alteració, HTTP 200 restauració, eliminació HTTP 200 i missatge GREEN. TDD HTTP: PATCH de comptes sense sessió HTTP 401 esperat. F2: `Proves HTTP completades`, incloent 401/403 esperats, recorregut i transicions. F3: `Proves F3 completades; metadades, permisos, fitxers, límits i auditoria verificats`, incloent 400/413, denegacions 401/403, URL del directori privat 404. Maven: RulesTest 3/3, DocumentIntegrityTest 5/5, total 8, 0 errors, 0 fallades, 0 omissions, BUILD SUCCESS. Cicle Red/Green/Refactor acreditat tècnicament al laboratori de Gisela. Revisió independent d'Emma i integració pendents. Persistència després de reiniciar amb fitxer i auditoria conservats: prova separada de TF-24 pendent.


### Revisió de secrets i límits

Revisió dels fitxers canviats entre `develop` (`acd3b16`) i `a372d8b`: cap `.env` ni clau real inclosos; `.gitignore` exclou `.env`, `.env.*` excepte exemple buit, fitxers de clau i `storage/`. Les claus constants dels tests són vectors públics ficticis. Aquesta revisió cobreix els canvis de la PR, no una auditoria exhaustiva de tot l'historial. La prova de persistència i revisió global resta a TF-24/TF-26.
