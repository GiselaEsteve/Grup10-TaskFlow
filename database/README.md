# Persistència TaskFlow

Referència de codi: TaskFlow_AA1.2_Codi(2).zip, indicat per l'equip el 18/12/2026.

Dues bases independents: `taskflow_app` (accounts, projects, project_members, tasks, comments, files) i `taskflow_audit` (audit_events). Els fitxers es desen al volum privat.

Els esquemes i `01-init.sh` coincideixen amb el paquet de referència. L'script està pensat per a la inicialització de Docker Compose amb credencials separades; no és una migració de dades existents. No executar sobre dades que es vulguin conservar.

L'API registra `LOGIN` / `FAILED`, `TASK_STATUS` / `SUCCESS` i `FILE_DELETE` / `SUCCESS`. Les proves i la verificació efectiva de privilegis queden pendents d'execució. No s'han acreditat amb aquest canvi.
