# Persistència TaskFlow — proposta revisada

Dues bases independents: `taskflow_app` (accounts, projects, project_members, tasks, comments, files) i `taskflow_audit` (audit_events). D6 resta fora de SQL. Els noms anglesos, rols ADMIN/MANAGER/MEMBER i estats PENDENT/EN_PROCES/EN_REVISIO/COMPLETADA requereixen coordinació amb backend. Es recupera l'assignació opcional completa del model anterior. Els permisos de negoci, perfil de la gestora, transicions, validació de fitxers i generació de hashes corresponen també al backend.

## Instal·lació
`01-init.sh` és exclusiu d'un clúster nou amb administrador `POSTGRES_USER` i variables d'entorn `APP_DB_PASSWORD` i `AUDIT_DB_PASSWORD` diferents. No executar sobre el clúster existent de Kali. No incloure secrets a Git. Els esquemes són transaccionals per separat; la creació de bases no és atòmica. Si falla, aturar i revisar manualment, sense eliminar bases automàticament. Cal confirmar l'entorn i preparar una migració específica amb còpia de seguretat per conservar les dades antigues.

## Auditoria
F37 LOGIN_FAILED, F38 TASK_STATUS_CHANGED, F39 FILE_DELETED. F2A15 i F2B19 no dupliquen esdeveniments. L'usuari d'auditoria només pot inserir els camps autoritzats; data i identificador generats pel servidor. No utilitzar INSERT RETURNING ni lectura amb aquest rol. Els identificadors no tenen FK entre bases. El backend ha de generar UUID, validar identificadors, evitar secrets i acordar el tractament de fallades d'auditoria. Representar timestamps en UTC.

## Proves pendents d'execució
En un clúster de proves inicialitzat, com a administrador: `psql -X -v ON_ERROR_STOP=1 -d taskflow_app -f database/tests/integrity.sql` i `psql -X -v ON_ERROR_STOP=1 -d taskflow_audit -f database/tests/permissions.sql`. La primera prova utilitza valors ficticis no autenticables i fa rollback. La segona comprova privilegis de catàleg, no connexions autenticades. Cal provar connexions pròpies i creuades amb credencials interactives, inserció d'auditoria, denegació de lectura i persistència real. No s'han executat aquestes proves en PostgreSQL durant la preparació del paquet.
