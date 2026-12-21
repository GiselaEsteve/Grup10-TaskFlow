"""TF-24: persistència abans/després d'un reinici real; només fixture fictícia local."""
import argparse
import datetime
import json
from pathlib import Path
import runpy
import subprocess
import uuid

ROOT = Path(__file__).resolve().parent.parent
STATE = ROOT / "build" / "persistencia-f4.json"
Client = runpy.run_path(str(ROOT / "scripts" / "proves-tdd-hmac.py"))["Client"]


def sql(database, query):
    result = subprocess.run(
        ["docker", "compose", "exec", "-T", "db", "psql", "-U", "postgres",
         "-d", database, "-At", "-v", "ON_ERROR_STOP=1", "-c", query],
        cwd=ROOT, check=True, capture_output=True, text=True)
    return json.loads(result.stdout.strip())


def contents(marker):
    return ("Document fictici de persistència " + marker + "\n").encode()


def upload(client, task, marker, name):
    boundary = "TaskFlow" + uuid.uuid4().hex
    payload = (f'--{boundary}\r\nContent-Disposition: form-data; name="file"; filename="{name}"\r\n'
               'Content-Type: application/octet-stream\r\n\r\n').encode()
    payload += contents(marker) + f"\r\n--{boundary}--\r\n".encode()
    return int(client.json(f"/tasks/{task}/files", "POST", payload, 201,
                           f"multipart/form-data; boundary={boundary}")["id"])


def audit(task, deleted):
    return sql("taskflow_audit", f"""
        SELECT coalesce(json_agg(e ORDER BY e.id),'[]'::json)
        FROM (SELECT id,occurred_at,action,result,actor_id,resource_id,request_id
              FROM audit_events
              WHERE (action='TASK_STATUS' AND resource_id={task})
                 OR (action='FILE_DELETE' AND resource_id={deleted})
             ) e""")


def check_app(manager, member, s):
    p, t, f = (int(s[k]) for k in ("project", "task", "file"))
    assert any(x["id"] == p and x["name"] == s["name"] for x in manager.json("/projects"))
    assert any(x["id"] == p for x in member.json("/projects"))
    assert any(x["id"] == s["member"] for x in manager.json(f"/projects/{p}/members"))
    tasks = member.json(f"/projects/{p}/tasks")
    task = next(x for x in tasks if x["id"] == t)
    assert task["status"] == "EN_PROCES" and task["assignee_id"] == s["member"]
    assert task["title"] == s["name"] and task["deadline"][:10] == s["deadline"]
    assert any(x["body"] == s["name"] and x["author"] == "membre" and x["created_at"]
               for x in manager.json(f"/tasks/{t}/comments"))
    listing = member.json(f"/tasks/{t}/files")
    assert any(x["id"] == f and x["original_name"] == "persistencia.txt"
               and x["size_bytes"] == len(contents(s["marker"])) for x in listing)
    assert all(x["id"] != s["deleted"] for x in listing)
    for client in (manager, member):
        status, body = client.request(f"/files/{f}")
        assert status == 200 and body == contents(s["marker"])
    assert member.request(f"/files/{s['deleted']}")[0] == 404
    print("APP: projecte, pertinença, tasca, termini, estat, comentari i metadades correctes")
    print("FITXER: descàrrega autenticada HTTP 200; bytes exactes i eliminació anterior conservada")


def prepare():
    if STATE.exists():
        raise SystemExit("Ja existeix una prova preparada; executa verifica abans d'iniciar-ne una altra.")
    admin, manager, member = (Client(n) for n in ("admin", "gestora", "membre"))
    mid = int(next(a["id"] for a in admin.json("/accounts") if a["username"] == "membre"))
    marker = uuid.uuid4().hex[:12]
    name = "Persistencia F4 " + marker
    deadline = str(datetime.date.today() + datetime.timedelta(days=7))
    p = int(manager.json("/projects", "POST", {"name": name}, 201)["id"])
    manager.json(f"/projects/{p}/members", "POST", {"accountId": mid}, 201)
    t = int(manager.json(f"/projects/{p}/tasks", "POST", {
        "title": name, "description": "Fixture fictícia TF-24",
        "assigneeId": mid, "deadline": deadline}, 201)["id"])
    member.json(f"/tasks/{t}/status", "PATCH", {"status": "EN_PROCES"})
    member.json(f"/tasks/{t}/comments", "POST", {"body": name}, 201)
    f = upload(member, t, marker, "persistencia.txt")
    deleted = upload(member, t, marker, "eliminar.txt")
    member.json(f"/files/{deleted}", "DELETE")
    s = dict(project=p, task=t, file=f, deleted=deleted, member=mid,
             marker=marker, name=name, deadline=deadline)
    check_app(manager, member, s)
    events = audit(t, deleted)
    assert len(events) == 2 and {e["action"] for e in events} == {"TASK_STATUS", "FILE_DELETE"}
    assert all(e["result"] == "SUCCESS" and e["actor_id"] == mid and e["occurred_at"]
               and str(uuid.UUID(e["request_id"])) == e["request_id"] for e in events)
    s["audit"] = events
    STATE.parent.mkdir(exist_ok=True)
    with STATE.open("x", encoding="utf-8") as out:
        json.dump(s, out, ensure_ascii=False)
    print("AUDIT: dos esdeveniments registrats i identificats")
    print("PREPARAT: reinicia backend i PostgreSQL sense eliminar el volum ni canviar .env")


def verify():
    s = json.loads(STATE.read_text(encoding="utf-8"))
    # Els identificadors es construeixen només des de la fixture local.
    for k in ("project", "task", "file", "deleted", "member"):
        s[k] = int(s[k])
    manager, member = Client("gestora"), Client("membre")
    check_app(manager, member, s)
    assert audit(s["task"], s["deleted"]) == s["audit"], "Auditoria anterior no coincideix"
    print("AUDIT: els mateixos dos esdeveniments, IDs, dates, actor, recurs i UUID conservats")
    print("PERSISTENCIA F4: APP, AUDIT I FITXER VERIFICATS (fixture conservada per revisio)")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("phase", choices=("prepara", "verifica"))
    args = parser.parse_args()
    (prepare if args.phase == "prepara" else verify)()
