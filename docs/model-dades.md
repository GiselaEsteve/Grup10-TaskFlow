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
