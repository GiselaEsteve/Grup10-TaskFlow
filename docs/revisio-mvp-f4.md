# TF-23 — Revisió de requisits del MVP (21/12/2026)

Base integrada `develop` a `acd3b16` (F3). Candidata F4 `bba7434` (PR #42 encara pendent de revisió). No es confon el codi disponible a la branca amb la integració.

| Requisit | Cobertura i evidència real | Pendent |
|---|---|---|
| R01 | API sessió, login/logout, comptes actius, ADMIN/MANAGER/MEMBER; F2/F3 i regressió `a372d8b`; UI administradora F2 | Reproducció independent |
| R02 | Projectes, membres, tasques, responsable, termini i estats; F2/F3, CU01–03 i RulesTest | Reproducció; persistència R07 |
| R03 | Consultes per recurs i comentaris amb autor/data; F2/F3 i UI membre | Reproducció |
| R04 | PDF/TXT, límits 5 MiB i 10, metadades i UUID privat, descàrrega/eliminació autoritzada; F3; HMAC validat a F4 | Error de descàrrega al portal; correcció d'aquesta branca i validació UI |
| R05 | React amb els tres perfils, formularis i accions; captures de F2/F3 | Build i prova UI del canvi F4 |
| R06 | API Java/Spring Boot, consultes parametritzades, sessió i CSRF, permisos i validació; regressió `a372d8b` | Reproducció |
| R07 | Dues bases independents i fitxers privats; permisos i auditoria F3, regressió F4 | Prova abans/després de reinici real (TF-24) |

Mancança concreta: l'enllaç de descàrrega React no tracta explícitament l'error 409 d'integritat. Es modifica el clic ordinari perquè només lliuri un Blob si la resposta és correcta; els errors es mostren mitjançant el mecanisme existent. El servidor continua essent l'autoritat de seguretat. No s'afegeixen funcions fora de l'abast. Prova aïllada Node amb fetch i DOM simulats: resposta 409 no crea descàrrega, resposta correcta sí. Build i navegador pendents.

Seguretat: RS01–RS03 i HMAC tenen evidències reals; RS04 (BCrypt, sessió, CSRF) té controls locals. HTTPS no està desplegat en aquest laboratori HTTP local. RS05: no s'observa limitació explícita de peticions/login a l'API actual; cal resoldre o documentar amb l'equip a TF-24/TF-26, no es declara verificat. No es declara confidencialitat amb HMAC, ni atomicitat distribuïda, ni reproducció en una altra màquina.

No es dupliquen les funcionalitats implementades de F2/F3 ni s'amplia l'abast funcional (xat, notificacions, etc.). Estat de TF-23: revisió estàtica feta; validació de la correcció UI i integració pendents.


## Prova manual UI F4

Amb frontend de la branca actual i backend actiu, obrir projecte `Persistencia F4 ...` de la fixture (gestora o membre), seleccionar tasca i descarregar `persistencia.txt`. Ha de descarregar bytes originals. Executar des de l'arrel `python3 scripts/prova-ui-integritat-f4.py altera`; només canvia un byte del TXT fictici identificat per la fixture desada, amb comprovació prèvia dels bytes. Repetir clic a la UI: ha de mostrar `Conflicte de dades o integritat`, sense descàrrega nova. En acabar, executar `python3 scripts/prova-ui-integritat-f4.py restaura` i repetir la descàrrega correcta. No alterar altres fitxers. Sintaxi del script correcta, prova UI real pendent. `npm audit` i `npm run build` també pendents per aquesta branca.


### Evidència UI real — 21/12/2026

Tres captures de Gisela: projecte fictici `Persistencia F4 5fba6c8bd38d`, sessió gestora. Primer `persistencia.txt` descarregat (47 bytes), després missatge `Conflicte de dades o integritat`, finalment dues descàrregues originals visibles de 47 bytes cadascuna (inclosa la posterior a restauració). Es constata el recorregut visual; no s'han aportat les sortides de npm audit/build ni les ordres d'alteració/restauració. L'HTTP 409 i la integritat exacta ja estan acreditats per les proves HTTP anteriors. RS05: s'afegeix limitació local, proves i límits a `docs/proves-rs05.md`; execució a Kali pendent.


### RS05 — prova real

Kali 21/12/2026: vint peticions login HTTP 403, número 21 HTTP 429/Retry-After 30 s, altres peticions HTTP 200, recuperació i 12 proves Maven correctes. La limitació local implementada queda acreditada en aquest abast; no és garantia de disponibilitat absoluta. Regresió final, npm audit/build i evidència visual de reinici pendents.


### Verificació final — 21/12/2026

Al commit `56c13b9`, npm audit indica 0 vulnerabilitats detectades i Vite 8.4.4 compila 15 mòduls correctament (658 ms). Reinici PostgreSQL observat, persistència de negoci/auditoria/fitxer acreditada. Regresió HMAC (409), TDD HTTP (401), F2/F3 completades i Maven 12/12. Es considera el MVP verificat tècnicament al laboratori de Gisela en l'abast R01–R07; revisió d'Emma, integració i reproducció independent pendents. HTTPS no desplegat, RS05 és local i la saturació general no s'ha provat per HTTP.
