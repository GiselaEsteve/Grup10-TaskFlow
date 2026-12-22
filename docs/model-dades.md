# Model de dades
## taskflow_app
accounts (1) — (N) projects per manager_id.
projects (N) — (N) accounts mitjançant project_members.
projects (1) — (N) tasks.
accounts (1) — (N) tasks per assignee_id.
tasks (1) — (N) comments i files; cada registre vincula l'autor.
files conserva el nom original, nom intern, tipus, mida i etiqueta HMAC. Els bytes són al volum local privat.

## taskflow_audit
audit_events: id, occurred_at, action, result, request_id, actor_id, resource_id. No hi ha credencials ni cossos de petició. Els identificadors d'actor i recurs són referències lògiques, no claus externes entre bases. El compte de l'API de negoci no pot connectar-se a la base interna, el d'auditoria només hi pot inserir.

Esquemes reproduïbles: database/schema/app.sql i audit.sql.

## Actualització F4
La clau HMAC no forma part de cap base: secret local de 32 bytes generat per setup-env.sh. integrity_tag autentica els bytes d'una pujada F4, no les metadades ni la confidencialitat. La càrrega de fitxers F3 no s'autentica retroactivament. L'usuari SQL de negoci només té SELECT/INSERT en taules de negoci, UPDATE d'active/status i DELETE en files, més ús de seqüències; el d'auditoria només INSERT i seqüència d'identitat a taskflow_audit. D1–D5 corresponen a negoci, D6 al volum privat i D7 a auditoria. Evidència: F3 permisos i registre; F4 56c13b9, persistència de dades, fitxer i dos mateixos esdeveniments d'auditoria després del reinici. No existeix una transacció distribuïda entre aquests tres recursos.
