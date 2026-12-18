-- Només en una base de proves nova: les seqüències poden avançar malgrat ROLLBACK.
BEGIN;
DO $$ DECLARE a bigint; b bigint; p bigint; BEGIN
 INSERT INTO public.accounts(username,password_hash,role) VALUES ('test_manager','NO_VALID_HASH','MANAGER') RETURNING id INTO a;
 INSERT INTO public.accounts(username,password_hash,role) VALUES ('test_member','NO_VALID_HASH','MEMBER') RETURNING id INTO b;
 INSERT INTO public.projects(name,manager_id) VALUES ('Prova',a) RETURNING id INTO p;
 BEGIN
 INSERT INTO public.tasks(project_id,assignee_id,title,description,deadline) VALUES(p,b,'Prova','Prova',current_date);
 RAISE EXCEPTION 'Assignació incorrecta acceptada';
 EXCEPTION WHEN foreign_key_violation THEN NULL; END;
 INSERT INTO public.project_members VALUES(p,b);
 INSERT INTO public.tasks(project_id,assignee_id,title,description,deadline) VALUES(p,b,'Prova','Prova',current_date);
 INSERT INTO public.tasks(title,description) VALUES('Sense assignació','Prova');
END $$;
ROLLBACK;
