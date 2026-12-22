# RS05 — Límit de peticions i disponibilitat local (21/12/2026)

Mancança identificada a la revisió TF-23. S'afegeixen dos pressupostos fixos, en memòria constant per procés, sincronitzats i amb rellotge monotònic:
- 300 peticions HTTP per 10 segons a tota la instància, abans del controlador.
- 20 invocacions del controlador de login per 30 segons, abans de CSRF, DB i BCrypt (peticions JSON vàlides sintàcticament).
- En superar un pressupost: HTTP 429, error genèric, Retry-After en segons i no-store. No s'emmagatzemen IP, usuari ni secrets als comptadors.

Decisió de llindars de l'assistent per a laboratori local, no acord de producció. Finestra fixa permet ràfegues a límits de finestres; un client pot consumir el pressupost compartit. Es reinicia amb el procés; no és límit distribuït ni per client, no mitiga DDoS de xarxa, no evita la saturació de connexions o parseig de cos abans de controlador. L'aplicació segueix escoltant només localhost. En producció caldria límit per origen/identitat, infraestructura i calibratge, fora de l'abast.

Proves: quatre JUnit de límit/finestra, arrodoniment, concurrència i validació. Harness JDK 21 aïllat executat: límit, arrodoniment, recuperació i concurrència correctes. Sintaxi Python correcta. Amb backend acabat de reiniciar, sense altres logins simultanis:
```bash
python3 scripts/proves-rs05.py
mvn -B -f backend/pom.xml test
```
Prova HTTP acotada: vint POST de login ficticis sense CSRF (403), petició 21 (429 i Retry-After), altres peticions encara 200, i reobertura després d'esperar la finestra. No verifica contrasenyes ni fa càrrega massiva. El pressupost general usa la mateixa classe provada unitàriament; encara no s'ha executat una saturació general HTTP. Repetir regressions després. Resultat real d'integració pendent de Kali.


## Resultats observats a Kali — 21/12/2026

Dues captures de Gisela, execució de `python3 scripts/proves-rs05.py` i `mvn -B -f backend/pom.xml test` amb el codi RS05 preparat a `b58a1a4` (el SHA no apareix a les captures). Sessió HTTP 200; vint peticions de login fictícies sense CSRF HTTP 403; petició 21 HTTP 429 amb Retry-After 30 s; altres peticions HTTP 200; després de la finestra HTTP 403, missatge RS05 LIMIT LOGIN I RECUPERACIO VERIFICATS. Maven: RulesTest 3, DocumentIntegrityTest 5, RequestBudgetTest 4; total 12, 0 errors, 0 fallades, 0 omissions, BUILD SUCCESS. Límits generals verificats al component de pressupost en proves unitàries; no s'ha provocat saturació general HTTP. Regressions F2/F3/HMAC a repetir en el commit final amb SHA visible.


Regressions posteriors amb SHA visible `56c13b9` (21/12/2026): persistència, HMAC, HTTP TDD, F2, F3 i Maven 12/12 correctes. No s'ha repetit el burst RS05 en aquest commit documental; la prova específica anterior està registrada a l'apartat de resultats.
