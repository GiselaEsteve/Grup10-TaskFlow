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
| GET/POST /tasks/{t}/files | multipart file (POST) | Usuari vinculat | Llista / alta 201 |
| GET /files/{f} | — | Usuari vinculat | Descàrrega com a adjunt |
| DELETE /files/{f} | — | Autor o gestora titular | Eliminació |

Errors F3: 400 dades invàlides, 401 sessió/credencials, 403 permís o CSRF, 404 recurs no disponible, 409 conflicte. Estats PENDENT, EN_PROCES, EN_REVISIO, COMPLETADA. Fitxers: PDF (signatura inicial) i TXT UTF-8 sense NUL, màxim 5 MiB i 10 documents per tasca; 413 si mida excedida. La signatura PDF no acredita que el contingut sigui segur. F3 no incorpora encara HMAC; registre intern F3 via taskflow_audit; control criptogràfic a F4.

Auditoria: LOGIN/FAILED, TASK_STATUS/SUCCESS, FILE_DELETE/SUCCESS; UUID generat per la petició al servidor i actor/recurs quan escau. No s'exposa cap endpoint de consulta d'auditoria.
