# TF-22 — Segon cicle TDD: integritat dels documents

Data de preparació: 21/12/2026. Relació: TF-21, TF-22 i proposta TF-19.

## Red

La propietat és que un usuari autoritzat no rebi bytes d'un document manipulats després de la pujada. El control positiu verifica una descàrrega normal (HTTP 200 i bytes exactes). La prova crea dades fictícies i altera només el seu propi TXT al directori privat, mantenint la mida. Espera HTTP 409 amb un error genèric, sense lliurar el document. Restaura els bytes originals en un bloc finally, comprova la descàrrega i elimina el document fictici. El projecte de prova es conserva.

Execució des de l'arrel del repositori local, amb PostgreSQL i backend en marxa:

```bash
git rev-parse --short HEAD
set -a
source .env
set +a
python3 scripts/proves-tdd-hmac.py
```

- Resultat previst abans d'implementar: HTTP 200 amb bytes alterats, error RED i codi de sortida no zero.
- Resultat real: pendent d'execució a Kali. S'ha comprovat la sintaxi Python, no el comportament del servidor.

## Green i Refactor

Pendents del resultat Red. S'implementarà HMAC-SHA-256 amb JCA, clau externa i comparació segura abans de servir bytes. Es tornarà a executar la mateixa prova i les regressions F2/F3. Es documentaran els resultats reals, commits i revisió, sense anticipar-ne l'èxit.
