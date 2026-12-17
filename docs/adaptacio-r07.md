# TF-05 — Adaptació de R07

Estat: proposta documental pendent de coordinació amb bases de dades i backend. No defineix migracions, endpoints ni un esquema SQL definitiu.

## Separació de la persistència

- `taskflow_app`: D1–D5, comptes i rols, projectes i membres, tasques, comentaris i metadades dels documents.
- `taskflow_audit`: D7, registre intern independent.
- D6: volum persistent local per al contingut dels documents.

React només accedeix a l'API REST. El servidor aplica autorització per identitat, perfil i recurs. Les connexions SQL han d'utilitzar credencials diferenciades i privilegis mínims. El compte de l'aplicació no ha de poder llegir la base interna. Les consultes han de ser parametritzades.

## Registre intern

Esdeveniments mínims: inici de sessió fallit, canvi d'estat i, segons RS02, eliminació de document. Cada registre inclou data i hora, acció, resultat, identificador de petició i identificadors d'actor i recurs quan siguin aplicables. No s'hi desen contrasenyes, tokens ni cossos de petició.

El resultat registrat ha de correspondre al resultat real de l'operació. Cal acordar el comportament davant fallades d'auditoria, la consistència amb la persistència de negoci, la retenció i els permisos d'escriptura i lectura. No s'assumeix una transacció atòmica entre les dues bases.

## Validació prevista

- Comprovar la persistència dels esdeveniments previstos i els camps obligatoris.
- Comprovar la separació efectiva de les credencials i l'absència de secrets als registres.
- Comprovar que React no té accés directe als magatzems.
- Contrastar el model SQL amb R01–R07 i RS01–RS05, inclosa la descripció de les tasques.
- Revisar la traçabilitat de TF-03 després de la seva integració, conservant els identificadors originals.

Resultats i evidències: pendents d'implementació i execució real. Coordinació: TF-04, TF-05, #17 i chat de TDD. No s'ha modificat `docs/decisions.md`.
