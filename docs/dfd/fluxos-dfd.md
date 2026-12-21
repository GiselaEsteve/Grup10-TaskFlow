# Fluxos DFD afectats per R07

Diagrames editables actuals: `docs/TaskFlow_DFD_original.drawio` i `docs/TaskFlow_DFD_AA12.drawio`.

- F37: P2 → D7 (inici de sessió fallit, `LOGIN` / `FAILED`).
- F38: P3 → D7 (canvi d'estat, `TASK_STATUS` / `SUCCESS`).
- F39: P5 → D7 (eliminació de document, `FILE_DELETE` / `SUCCESS`).
- F2A15: P3.4 → D7, i F2B19: P5.4 → D7; detalls de nivell 2, no impliquen duplicar els esdeveniments.

D1–D5: `taskflow_app`; D6: volum privat; D7: `taskflow_audit`. Referència: el ZIP indicat per l'equip. Verificació efectiva F3: LOGIN, TASK_STATUS i FILE_DELETE amb UUID, data, actor i recurs quan escau (evidencies/f3-revisio-2026-12-21.md). A F4, P5 verifica l'HMAC dels bytes abans de retornar-los al client; control dins del recorregut existent D6–P5, no nova base ni flux extern. Els pressupostos locals RS05 operen a l'entrada HTTP i al login. Persistència de D1–D7 acreditada en l'abast de la fixture a 56c13b9. Els DFD editables es mantenen com a diagrames de flux del disseny; aquests controls interns es detallen aquí, no es presenta un redisseny gràfic.
