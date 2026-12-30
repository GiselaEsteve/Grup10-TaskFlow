# F5 — Validació preliminar de la build

**Data:** 29/12/2026. **Entorn:** Kali Linux existent de Gisela Esteve. **Commit font:** `948fe8b` (develop abans de la PR #45). Les captures originals mostren l'execució real. La marca horària de Kali és -05:00; no s'interpreta com una hora local de Barcelona.

| Captura | Resultat observat |
|---|---|
| [01-entorn-git.webp](f5-captures/01-entorn-git.webp) | Entorn i develop 948fe8b: Java 25.0.5.1, Maven 3.9.16, Node 24.22.2, npm 12.2.2, Docker Compose 2.40.3-3. |
| [02-npm-audit-build.webp](f5-captures/02-npm-audit-build.webp) | npm ci, audit (0 vulnerabilitats detectades) i Vite 8.4.4 correcte (758 ms). |
| [03-maven-package.webp](f5-captures/03-maven-package.webp) | Maven clean package: RulesTest 3, DocumentIntegrityTest 5 i RequestBudgetTest 4; 12/12, 0 errors/fallades/omissions, BUILD SUCCESS. |
| [04-jar-postgresql.webp](f5-captures/04-jar-postgresql.webp) | JAR executable de 22 MB, index.html i JS/CSS dins BOOT-INF/classes/static; PostgreSQL iniciant (encara no accepta connexions). |
| [05-arrencada-jar.webp](f5-captures/05-arrencada-jar.webp) | pg_isready accepta connexions; Java -jar amb .env local, Spring Boot 4.1.1 i Tomcat port 3001. |
| [06-login-jar.webp](f5-captures/06-login-jar.webp) | Pantalla de login servida pel JAR a 127.0.0.1:3001. |
| [07-projecte-gestora.webp](f5-captures/07-projecte-gestora.webp) | Sessió gestora, projecte existent, membre i tasca completada. |
| [08-detall-tasca.webp](f5-captures/08-detall-tasca.webp) | Detall de la tasca amb comentari fictici i formulari de documents; no acredita nova pujada/descàrrega. |
| [09-artefactes-sha256.webp](f5-captures/09-artefactes-sha256.webp) | Artefactes preliminars: JAR 22 MB, frontend.tar.gz 72 KB, SHA256SUMS; els dos hashes verifiquen OK. |

## Abast i límits
- Els artefactes preliminars resideixen localment a `build/preliminar-948fe8b/`; no s'han publicat ni es reutilitzen com a build definitiva.
- No s'ha executat el nou script a la branca release; els resultats anteriors corresponen a l'execució manual real. No s'ha verificat un clon net, bases noves, ni la regressió HTTP completa en F5. Les verificacions anteriors F4 es conserven al seu registre.
- La PR #45 es va integrar a develop (`85f2e9c`) després d'aquestes proves. El document de decisions humanes encara està pendent. La build candidata d'Emma, el clon independent de Gisela i etiqueta/release resten pendents.
- Captures originals recuperades de la conversa i incorporades amb autorització, sense canviar-ne els bytes. No s'han observat credencials ni claus a les captures; els projectes i comentaris són de prova.

## Validació del nou procediment
- Pendent execució real per l'equip amb les versions indicades al README.
- TF-27: identificar font, generar artefactes, comprovar hashes i JAR, revisar instruccions i preparar la candidata.
- TF-28: clon net en una altra màquina/VM Linux, identificar commit, verificar artefactes distribuïts, reconstruir, preparar les dues bases, arrancar el JAR, executar proves HTTP/F2/F3/F4 i documentar resultats reals.
- TF-29: només després de superar TF-28 i completar F4 es podrà publicar la release i integrar main/develop.
