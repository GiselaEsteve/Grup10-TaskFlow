# TF-05 — Adaptació de R07

Estat: adaptació documental al model versionat 407467c, per indicació de l’usuària. Pendent de revisió de l’equip i verificació efectiva. No defineix migracions ni endpoints.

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

## Correspondència física

| Magatzem | Persistència física de referència |
|---|---|
| D1 | `taskflow_app.accounts` |
| D2 | `taskflow_app.projects`, `taskflow_app.project_members` |
| D3 | `taskflow_app.tasks` |
| D4 | `taskflow_app.comments` |
| D5 | `taskflow_app.files` |
| D6 | Volum persistent local, fora de SQL |
| D7 | `taskflow_audit.audit_events` |

Referència versionada: `407467c`. Els identificadors SQL són `bigint`; els perfils físics són `ADMIN`, `MANAGER`, `MEMBER`. Els estats són `PENDENT`, `EN_PROCES`, `EN_REVISIO`, `COMPLETADA`. Aquestes equivalències no modifiquen el contracte HTTP. La representació dels identificadors a Java i JavaScript resta pendent de coordinació.

## Contracte intern de persistència (no HTTP)

`audit_events`: `id` i `occurred_at` generats per PostgreSQL; `request_id` UUID obligatori; `actor_id` i `resource_id` bigint positius o nuls. F37 correspon a `LOGIN_FAILED`, F38/F2A15 a `TASK_STATUS_CHANGED` i F39/F2B19 a `FILE_DELETED`. El resultat admet `SUCCESS`, `FAILURE`, `DENIED`; cal validar-ne la coherència al servidor. Un inici fallit pot no tenir actor conegut. Els identificadors són referències lògiques sense FK entre bases. L'esquema no conté els estats anterior i posterior; si calen per acreditar RS02, cal acordar-ne la representació abans de canviar el model.

El rol `taskflow_audit_user` només té INSERT sobre els camps autoritzats, sense SELECT, UPDATE ni DELETE; no s'ha d'utilitzar INSERT RETURNING. El rol `taskflow_app_user` té SELECT, INSERT i UPDATE sobre les sis taules i DELETE sobre files. Cal verificar el mínim privilegi i les connexions reals. No es pressuposa atomicitat entre negoci, auditoria i volum.

## Diferències i dependències

Es pren la nomenclatura nova com a referència documental, sense donar per aprovats tots els canvis funcionals: unicitat del títol, cascada de membres, límits de longitud i migració del model anterior requereixen coordinació. `integrity_tag` és obligatori però no acredita cap algoritme ni control criptogràfic (#19). No executar `01-init.sh` sobre el clúster existent. Les proves SQL versionades no s'han executat en aquesta revisió.
