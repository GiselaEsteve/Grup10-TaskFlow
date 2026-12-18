# Contracte de l'API REST
Base: /api. Totes les operacions protegides comproven una sessió local activa i els permisos al servidor. POST/PATCH/DELETE requereixen X-CSRF-Token obtingut de GET /session. Les respostes d'error no inclouen secrets. Les mutacions sense cos retornen 200, les altes 201.

| Mètode i recurs | Entrada | Permís | Resultat |
|---|---|---|---|
| GET /session | — | Públic | user (o null), csrf |
| POST /login | username,password | CSRF | actor; 401 si no és vàlid |
| POST /logout | — | Sessió | Invalida sessió |
| GET /accounts | — | ADMIN | Llista de comptes |
| PATCH /accounts/{id} | active booleà | ADMIN, no a si mateix | Actualització |
| GET /members | — | MANAGER | Membres actius |
| GET /projects | — | MANAGER o MEMBER | Projectes autoritzats |
| POST /projects | name | MANAGER | id,name |
| GET /projects/{p}/members | — | Gestora titular | Membres del projecte |
| POST /projects/{p}/members | accountId | Gestora titular | Alta |
| GET /projects/{p}/tasks | — | Titular o membre | Tasques |
| POST /projects/{p}/tasks | title,description,assigneeId,deadline (ISO) | Gestora titular | Tasca |
| PATCH /tasks/{t}/status | status | Responsable o gestora, segons transició | Canvi |
| GET/POST /tasks/{t}/comments | body (POST) | Usuari vinculat | Llista/alta |



Errors F2: 400 dades invàlides, 401 sessió/credencials, 403 permís o CSRF, 404 recurs no disponible, 409 conflicte. Estats PENDENT, EN_PROCES, EN_REVISIO, COMPLETADA. Fitxers i auditoria es completaran a F3.
