"""Prova defensiva acotada local; reiniciar el backend abans d'executar."""
import json
import time
import urllib.error
import urllib.request

BASE = "http://127.0.0.1:3001/api"
opener = urllib.request.build_opener(urllib.request.ProxyHandler({}))


def request(path, method="GET"):
    data = b'{"username":"fixture-rs05","password":"ficticia"}' if method == "POST" else None
    r = urllib.request.Request(BASE + path, data=data, method=method,
                               headers={"Content-Type": "application/json"})
    try:
        with opener.open(r, timeout=10) as res:
            return res.status, res.read(), res.headers
    except urllib.error.HTTPError as err:
        return err.code, err.read(), err.headers


def main():
    assert request("/session")[0] == 200
    print("Control positiu: sessió HTTP 200")
    for i in range(20):
        status, _, _ = request("/login", "POST")
        assert status == 403, f"Petició {i+1}: esperat 403, rebut {status}; reinicia i repeteix"
    print("20 peticions de login fictícies sense CSRF: HTTP 403 (sense verificar contrasenyes)")
    status, body, headers = request("/login", "POST")
    assert status == 429
    assert set(json.loads(body)) == {"error"}
    wait = int(headers["Retry-After"])
    assert 1 <= wait <= 30
    print(f"Petició 21: HTTP 429; Retry-After {wait} s")
    assert request("/session")[0] == 200
    print("Altres peticions: HTTP 200")
    time.sleep(wait + 1)
    assert request("/login", "POST")[0] == 403
    print("Després de la finestra: HTTP 403 esperat; límit recuperat")
    print("RS05: LIMIT LOGIN I RECUPERACIO VERIFICATS")


if __name__ == "__main__":
    main()
