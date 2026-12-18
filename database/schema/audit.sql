BEGIN;
REVOKE ALL ON SCHEMA public FROM PUBLIC;
CREATE TABLE public.audit_events (
 id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 occurred_at timestamptz NOT NULL DEFAULT now(),
 action text NOT NULL CHECK(action IN ('LOGIN_FAILED','TASK_STATUS_CHANGED','FILE_DELETED')),
 result text NOT NULL CHECK(result IN ('SUCCESS','FAILURE','DENIED')),
 request_id uuid NOT NULL,
 actor_id bigint CHECK(actor_id > 0),
 resource_id bigint CHECK(resource_id > 0)
);
CREATE INDEX audit_events_request_id_idx ON public.audit_events(request_id);
GRANT USAGE ON SCHEMA public TO taskflow_audit_user;
GRANT INSERT (action,result,request_id,actor_id,resource_id) ON public.audit_events TO taskflow_audit_user;
COMMIT;
