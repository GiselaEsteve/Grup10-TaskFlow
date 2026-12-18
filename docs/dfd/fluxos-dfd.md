# Fluxos DFD afectats per R07

Diagrames editables actuals: `docs/TaskFlow_DFD_original.drawio` i `docs/TaskFlow_DFD_AA12.drawio`.

- F37: P2 → D7 (inici de sessió fallit, `LOGIN` / `FAILED`).
- F38: P3 → D7 (canvi d'estat, `TASK_STATUS` / `SUCCESS`).
- F39: P5 → D7 (eliminació de document, `FILE_DELETE` / `SUCCESS`).
- F2A15: P3.4 → D7, i F2B19: P5.4 → D7; detalls de nivell 2, no impliquen duplicar els esdeveniments.

D1–D5: `taskflow_app`; D6: volum privat; D7: `taskflow_audit`. Referència: el ZIP indicat per l'equip. Verificació efectiva pendent.
