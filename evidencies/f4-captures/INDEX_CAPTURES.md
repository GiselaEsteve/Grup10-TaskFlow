# Índex de captures tècniques F4 — TaskFlow

Captures originals aportades els dies 21 i 22 de desembre de 2026. Els fitxers d’imatge es conserven byte a byte; només se n’han canviat els noms i l’organització.

Les captures d’incidències inicials no són evidències de proves superades. Aquest arxiu no acredita la reproducció independent en una segona màquina ni conté captures dels prompts IA. La referència a un SHA només s’atribueix quan consta a la captura o a la seqüència original.

| Fitxer dins el ZIP | Nom original | Contingut | SHA-256 del fitxer |
|---|---|---|---|
| 01-tdd/01-entorn-inicial.webp | image(20261221-180102).webp | Preparació de l’entorn, branca TDD i PostgreSQL. | `e5d337d3cb46b201ae6dd8a7317df164f4f76e97f5b828c155e7ed341172605a` |
| 01-tdd/02-incidencia-connexio.webp | image(20261221-180111).webp | Incidència inicial de connexió; no és l’evidència RED. | `24d7ad34ddd4773acd2768a085710f7788b6a6765a7f95c4654d1e2a324083ef` |
| 01-tdd/03-red-ded1f9d.webp | image(20261221-180205).webp | RED real del segon cicle; commit ded1f9d. | `db0e357136703974fbf4bb8d33fdc8a5609a319e384f5efcda7f213e10544c6f` |
| 01-tdd/04-green-3ca44a8.webp | image(20261221-180853).webp | GREEN real; commit 3ca44a8. | `96d8d50d0ff5295b3d66fcae6a01cf233b61e834a41d360a351c57f013621584` |
| 01-tdd/05-green-junit.webp | image(20261221-180910).webp | Resultat JUnit 8/8 després de GREEN. | `47278698195301ac68201481cd327ff129b6f12f1836d43f7f8b134ae7dd53e4` |
| 01-tdd/06-refactor-a372d8b.webp | image(20261221-181240).webp | Refactor i inici de regressions; commit a372d8b. | `c9935d354d61925be263db5b0397565b1eb292e0ef2377623f5a3ba357c71cb5` |
| 01-tdd/07-refactor-regressio-f2.webp | image(20261221-181303).webp | Regressió F2. | `d1994bc9d77adeebf0f915b1121c676874554daf3f871a12949919994aa98f23` |
| 01-tdd/08-refactor-regressio-f3-inici.webp | image(20261221-181319).webp | Regressió F3, primera part. | `7cb575a359180e4ebf508d0aa5d1312bdcc32a8ca65106a30fcebe1b18238b21` |
| 01-tdd/09-refactor-regressio-f3-fitxers.webp | image(20261221-181336).webp | Regressió F3, segona part. | `a8324daa82e50f0c9d964ab5663c47be58ac6f24f1831c27818a54f0d3f8fa8c` |
| 01-tdd/10-refactor-auditoria.webp | image(20261221-181357).webp | Final de F3 i inici del resultat Maven. | `182f4fbdf167b79bdfd7bd9b960a2be1d9228c320f9766679b420505eec665ef` |
| 01-tdd/11-refactor-junit.webp | image(20261221-181410).webp | Maven 8/8, BUILD SUCCESS. | `7f8db7dd5f846ee43ad914c4d6008b694779eb1e741fc9cc1f9a20375417eb02` |
| 02-persistencia-i-ui/01-persistencia-prepara-inici.webp | image(20261221-183303).webp | Canvi a la branca de persistència i inici de la preparació. | `bbf79cd47cb0b3d27b4c5e2e0c35f0c996b4be8f29f5d8b3e9e622c6f5c4879d` |
| 02-persistencia-i-ui/02-persistencia-prepara-final.webp | image(20261221-183315).webp | Fixture preparada i verificacions inicials. | `d32318cf7f5c9f88981e4f2d87242943755e9cf4c0e24acd9e4ee23d188f3a16` |
| 02-persistencia-i-ui/03-persistencia-verifica.webp | image(20261221-183438).webp | Verificació de la persistència. | `b9a68d219fb3221f6491e3c15ea8104dffce38770676df1179b4c6b2a04cecac` |
| 02-persistencia-i-ui/04-descarrega-original.webp | image(20261221-184151).webp | Descàrrega legítima del document fictici, 47 bytes. | `420ff1b2b0311de4e681a40689591cbf8fca7bf2e0d129a73b5571ed99011639` |
| 02-persistencia-i-ui/05-conflicte-integritat.webp | image(20261221-184238).webp | Missatge de conflicte d’integritat a React. | `9345b7c3deb96221e5af9765938d559e5b7c8aaa7410d604ee72400b7a3c778a` |
| 02-persistencia-i-ui/06-descarrega-restaurada.webp | image(20261221-184341).webp | Descàrrega correcta posterior, 47 bytes. | `6fe8c30ffdeba8c017ccf0e54db16a433d98bf5af084021aa02cf61f1e88898f` |
| 03-validacio-final-f4/01-rs05.webp | image(20261221-190303).webp | Verificació del límit de peticions i recuperació. | `a9560bd96b73913ae023e6425e2b0157b56eca1930eea81782643822fbaa4b51` |
| 03-validacio-final-f4/02-rs05-junit.webp | image(20261221-190314).webp | Maven 12/12. | `60deff93d2d4347ff282dee3792cfab04bf032f553153d3de8cd781de02eb2d9` |
| 03-validacio-final-f4/03-npm-audit-build.webp | image(20261221-190711).webp | Auditoria de dependències i build del frontend, commit 56c13b9. | `ea7adf71dcf4833a357242d26fec2a9503143db6b4a309cb40a6b7afb2c39939` |
| 03-validacio-final-f4/04-reinici-db.webp | image(20261221-190739).webp | Reinici PostgreSQL i acceptació de connexions. | `b93a76eab7c57f2ba82a5d741d803f30e0a546c82df683bf0c028ff9c24ba0d8` |
| 03-validacio-final-f4/05-persistencia-final.webp | image(20261221-191013).webp | Persistència verificada a 56c13b9. | `6d63e9eb61e0eb39cc8780142b0583f70b8ad175fdfbd42cc0ff71e7ae55036c` |
| 03-validacio-final-f4/06-integritat-regressio-inici.webp | image(20261221-191030).webp | Control d’integritat i inici de les regressions. | `9f9f7926345b03d6d3e57efb7b273bd926c136d7100bfaa8291f0372cd20d0cb` |
| 03-validacio-final-f4/07-regressio-f2-f3.webp | image(20261221-191044).webp | Final de F2 i inici de F3. | `c305575c37ccae11d19c786de56aedd0c57c55ab95aa88865de62b1187183576` |
| 03-validacio-final-f4/08-regressio-f3-fitxers.webp | image(20261221-191057).webp | Resultats de la prova F3. | `af21b4b0733d4e31021e5d5d5c5d69c259d139493046cf00f25b7a8cf14a3658` |
| 03-validacio-final-f4/09-regressio-f3-auditoria.webp | image(20261221-191131).webp | Final F3, auditoria i inici de Maven. | `5cfd17f812c1cbd5d50989f18c30063285f80209d3b38d8f37296b76492ec6bd` |
| 03-validacio-final-f4/10-junit-final.webp | image(20261221-191156).webp | 12 proves, 0 fallades/errors/omissions, BUILD SUCCESS. | `325c22176b8463137fe1e3963240d46d2b8f0b9b75531cd549be5e4b87361959` |
| 04-develop-22-12/01-estat-inicial.webp | image(20261222-212959).webp | Estat inicial de la branca i serveis abans d’actualitzar. | `96bfc0eb75df3d88c9914433defc081461bb4f545b8f8a3383bf90be1b746b70` |
| 04-develop-22-12/02-actualitzacio-develop-inici.webp | image(20261222-213110).webp | Actualització de develop, primera part. | `e6771ce6f3858314385a9323ec0e08edc0a726b6ecf3837aebd8afb3fedc7fff` |
| 04-develop-22-12/03-actualitzacio-develop-2.webp | image(20261222-213137).webp | Actualització de develop, segona part. | `bdb4742a9880994671e34a024e60fc5d1013a638def9187706ca73a3f9facb3b` |
| 04-develop-22-12/04-actualitzacio-develop-3.webp | image(20261222-213207).webp | Actualització de develop, tercera part. | `06ea640bfe00e92763b9cd2d3dfe789eb5bd1152994bccab37f09613171f0266` |
| 04-develop-22-12/05-actualitzacio-develop-4.webp | image(20261222-213230).webp | Actualització de develop, quarta part. | `6420ff0368781cbc663a60a8a55a2d92c37338ad525474a10d69751cfc75cc97` |
| 04-develop-22-12/06-actualitzacio-develop-sha.webp | image(20261222-213251).webp | Actualització de develop, identificació del commit 948fe8b. | `5df4374334bc1cc90b37691d160d964fc1923b52cbaaf26101fc795e3306fdfb` |
| 04-develop-22-12/07-arrencada-db.webp | image(20261222-213303).webp | Arrencada de la base de dades; comprovació inicial encara no preparada. | `c7cf7e11ac0dfbddedb886bde3f0eab429f0726c907e24778c182d7513d52b70` |
| 04-develop-22-12/08-db-npm-audit-build.webp | image(20261222-213410).webp | PostgreSQL accepta connexions, npm audit i build Vite. | `1697789ffa8e2b06c2fc62f3ce34fa980603e249c053d4822f35533bc01fe4ad` |
| 04-develop-22-12/09-junit-12.webp | image(20261222-213446).webp | Compilació Maven i 12 proves superades. | `9f415e6c63bd2363e7870250f7b32d38f89e829aa1278724d697a7290e8cc724` |
| 04-develop-22-12/10-junit-resultat-final.webp | image(20261222-213458).webp | Resum Maven 12/12, 0 errors i fallades, BUILD SUCCESS. | `0052960a0c8478f09b9dc815af1d2fcd7d67dbfae78404121fa71c6a945c5cab` |
| 04-develop-22-12/11-npm-audit-build-detall.webp | image(20261222-213717).webp | Captura complementària de npm audit i compilació. | `b1fdf37d101c63c0a9fa6013fb294c11f5c24a92dc3a4f598e93c8e0b0415ec8` |
| 04-develop-22-12/12-mvp-react.webp | image(20261222-213815).webp | Portal React i tasca completada. | `5e091ab5baa257d272954a4bb77d63dd577444d7dcb9bc9ecf03a318c84a2f28` |
| 04-develop-22-12/13-dues-bases.webp | image(20261222-213900).webp | Confirmació de taskflow_app i taskflow_audit a 948fe8b. | `0b33f8e1acdb9d5ba1137035debbf87a7696a013278593d6d907aa674fc15313` |
