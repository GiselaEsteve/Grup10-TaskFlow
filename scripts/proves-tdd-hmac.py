"""TF-22: prova HTTP d'integritat, només amb TaskFlow local i dades fictícies."""
import datetime
import http.cookiejar
import json
import os
from pathlib import Path
import subprocess
import urllib.error
import urllib.request
import uuid

BASE = "http://127.0.0.1:3001/api"
ROOT = Path(__file__).resolve().parent.parent
PW = os.environ["TASKFLOW_DEMO_PASSWORD"]


class Client:
    def __init__(self, username):
        self.http = urllib.request.build_opener(
            urllib.request.ProxyHandler({}),
            urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()))
        self.csrf = ""
        self.csrf = self.json("/session")["csrf"]
        self.json("/login", "POST", {"username": username, "password": PW})
        self.csrf = self.json("/session")["csrf"]

    def request(self, path, method="GET", data=None, ctype="application/json"):
        headers = {"X-CSRF-Token": self.csrf}
        if data is not None:
            headers["Content-Type"] = ctype
            if not isinstance(data, bytes):
                data = json.dumps(data).encode()
        req = urllib.request.Request(BASE + path, data=data, headers=headers, method=method)
        try:
            with self.http.open(req, timeout=30) as res:
                return res.status, res.read()
        except urllib.error.HTTPError as err:
            return err.code, err.read()

    def json(self, path, method="GET", data=None, expect=200, ctype="application/json"):
        status, body = self.request(path, method, data, ctype)
        print(f"{method} {path}: HTTP {status}")
        assert status == expect, f"Preparació: HTTP {status}; esperat {expect}"
        return json.loads(body) if body else None


def main():
    admin, manager, member = (Client(n) for n in ("admin", "gestora", "membre"))
    member_id = next(a["id"] for a in admin.json("/accounts") if a["username"] == "membre")
    project = manager.json("/projects", "POST", {"name": "TDD F4 " + uuid.uuid4().hex[:8]}, 201)["id"]
    manager.json(f"/projects/{project}/members", "POST", {"accountId": member_id}, 201)
    task = manager.json(f"/projects/{project}/tasks", "POST", {
        "title": "TDD integritat", "description": "Dades fictícies",
        "assigneeId": member_id,
        "deadline": str(datetime.date.today() + datetime.timedelta(days=7))}, 201)["id"]
    original = b"Document fictici TaskFlow F4: A\n"
    changed = original.replace(b": A", b": B")
    assert len(changed) == len(original) and changed != original
    boundary = "TaskFlow" + uuid.uuid4().hex
    payload = (f'--{boundary}\r\nContent-Disposition: form-data; name="file"; filename="tdd-f4.txt"\r\n'
               'Content-Type: application/octet-stream\r\n\r\n').encode()
    payload += original + f"\r\n--{boundary}--\r\n".encode()
    fid = int(member.json(f"/tasks/{task}/files", "POST", payload, 201,
                          f"multipart/form-data; boundary={boundary}")["id"])
    path = f"/files/{fid}"
    try:
        status, body = manager.request(path)
        assert status == 200 and body == original, "La descàrrega original ha de funcionar"
        print("Control positiu: HTTP 200; bytes originals correctes")
        internal = subprocess.run(
            ["docker", "compose", "exec", "-T", "db", "psql", "-U", "postgres",
             "-d", "taskflow_app", "-At", "-v", "ON_ERROR_STOP=1",
             "-c", f"SELECT internal_name FROM files WHERE id={fid}"],
            cwd=ROOT, check=True, capture_output=True, text=True).stdout.strip()
        assert str(uuid.UUID(internal)) == internal, "Identificador no vàlid"
        storage = ROOT / "storage"
        disk = storage / internal
        assert not storage.is_symlink() and not disk.is_symlink() and disk.is_file()
        assert disk.read_bytes() == original, "El fitxer de prova no coincideix"
        try:
            disk.write_bytes(changed)
            assert disk.read_bytes() == changed
            status, body = manager.request(path)
            print(f"Fitxer fictici alterat: HTTP {status}; esperat 409")
        finally:
            disk.write_bytes(original)
            assert disk.read_bytes() == original
        restored_status, restored_body = manager.request(path)
        assert restored_status == 200 and restored_body == original
        print("Control positiu després de restaurar: HTTP 200")
        if status == 200 and body == changed:
            raise AssertionError("RED: el servidor lliura bytes alterats sense detectar-los")
        assert status == 409, "Resultat inesperat; no acredita el control"
        assert original not in body and changed not in body
        error = json.loads(body)
        assert set(error) == {"error"} and isinstance(error["error"], str)
        for secret in (PW, manager.csrf, internal, "integrity_tag", "internal_name"):
            assert not secret or secret.encode().lower() not in body.lower()
        print("GREEN: alteració rebutjada amb HTTP 409 i error genèric")
    finally:
        member.json(path, "DELETE")
        print("Document fictici eliminat; projecte de prova conservat")


if __name__ == "__main__":
    main()
