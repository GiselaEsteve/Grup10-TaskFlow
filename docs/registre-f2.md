# Registre IA — F2
- Data: 18/12/2026.
- Eina: ChatGPT amb GitHub i entorn de revisió.
- Prompt literal: «vale ahora vamos a hacer la entrega del dia 18 y luego ya haremos lo que falta de que emma revise y apruebe las cuatro pr y lo de verificar el funcionamiento en kali. tengo una pregunta, has subido todo el zip?»
- Proposta executada: integrar de manera progressiva les funcionalitats del ZIP de F2, retirant la pantalla de demostració F1 i reservant fitxers, auditoria i HMAC per a les fites següents.
- Canvi proposat d'IA: ordre d'identitat i CSRF de les mutacions protegides; prova HTTP específica preparada abans del canvi, sense resultats Red/Green inventats.
- Verificació: revisió de codi i compilació de sintaxi Python. Red i Green executats a Kali; resultats reals a docs/tdd-f2.md. Regressió HTTP i JUnit superades a Kali; recorreguts React verificats, resta revisió.
- Revisió/acceptació humana: pendent; les PR de F1 ja estan integrades, les de F2 continuen pendents de revisió.

- Seguiment: l'equip ha facilitat les captures de les proves Red i Green executades a Kali. L'assistent ha documentat els resultats i ha proposat centralitzar la seqüència d'identitat i CSRF, regressió executada amb èxit.

- Validació aportada per l'equip: commit aa38767, HTTP completat i RulesTest 3/3. L'assistent ha registrat la transcripció i actualitzat els criteris amb evidència.

- Validació UI aportada per Gisela: inici de sessió, admin, gestora, membre, tasca completada i build/auditoria npm. L'assistent registra les captures originals i els resultats, sense generar evidències fictícies.
