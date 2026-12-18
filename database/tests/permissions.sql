-- Executar com a administrador a taskflow_audit. No modifica dades.
DO $$ BEGIN
 IF has_database_privilege('taskflow_app_user','taskflow_audit','CONNECT') OR has_database_privilege('taskflow_audit_user','taskflow_app','CONNECT') THEN RAISE EXCEPTION 'Connexió creuada permesa'; END IF;
 IF NOT has_database_privilege('taskflow_app_user','taskflow_app','CONNECT') OR NOT has_database_privilege('taskflow_audit_user','taskflow_audit','CONNECT') THEN RAISE EXCEPTION 'Connexió pròpia denegada'; END IF;
 IF NOT has_column_privilege('taskflow_audit_user','public.audit_events','action','INSERT') OR has_any_column_privilege('taskflow_audit_user','public.audit_events','SELECT') OR has_any_column_privilege('taskflow_audit_user','public.audit_events','UPDATE') OR has_table_privilege('taskflow_audit_user','public.audit_events','DELETE') OR has_table_privilege('taskflow_audit_user','public.audit_events','TRUNCATE') OR has_column_privilege('taskflow_audit_user','public.audit_events','occurred_at','INSERT') THEN RAISE EXCEPTION 'Privilegis auditoria incorrectes'; END IF;
END $$;
