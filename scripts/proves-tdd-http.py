"""Contracte HTTP de TF-13. Només contra TaskFlow local en execució."""
import json
import urllib.request
from urllib.error import HTTPError

url = "http://127.0.0.1:3001/api/accounts/1"
request = urllib.request.Request(url, data=json.dumps({"active": False}).encode(),
                                 headers={"Content-Type": "application/json"}, method="PATCH")
try:
    with urllib.request.urlopen(request, timeout=5) as response:
        status = response.status
except HTTPError as error:
    status = error.code
print(f"PATCH /api/accounts/1 sense sessió: HTTP {status}; esperat 401")
assert status == 401, f"Contracte d'autenticació: esperat 401, obtingut {status}"
