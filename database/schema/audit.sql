REVOKE CREATE ON SCHEMA public FROM PUBLIC;
CREATE TABLE audit_events(id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,occurred_at timestamptz NOT NULL DEFAULT now(),action text NOT NULL,result text NOT NULL,request_id uuid NOT NULL,actor_id bigint,resource_id bigint);
GRANT USAGE ON SCHEMA public TO taskflow_audit_user;
GRANT INSERT ON audit_events TO taskflow_audit_user;
GRANT USAGE ON SEQUENCE audit_events_id_seq TO taskflow_audit_user;
