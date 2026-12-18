# Estat actual del projecte TaskFlow – AA1.2

Actualització real: 18/12/2026. Data prevista F1: 11/12/2026. Desviació registrada: la integració s'ha preparat el 18/12/2026 a partir del ZIP de referència de l'equip.

| Issue | Estat constatat | Referència |
|---|---|---|
| TF-01 | Issue tancada anteriorment; revisió remota actual feta, evidències inicials Kali no reexecutades | #1 |
| TF-02 | main/develop, issues, fites i PR existents. Cal confirmar accés de les dues integrants, invitació al professor i identitat Git local | #2 |
| TF-03 | MVP i traçabilitat alineats amb ZIP; revisió humana pendent | #31 |
| TF-04 | Configuració reproduïble preparada; execució i permisos pendents de Kali | #34 |
| TF-05 | Model i DFD editables alineats amb ZIP; revisió humana pendent | #32 |
| TF-06 | Circuit inicial implementat; execució completa i captura pendents | #33 |

Equip: Gisela Esteve i Emma Rosendo. Entorn previst: Kali Linux i Visual Studio Code. Les aportacions d'IA i verificacions queden registrades a docs/us-ia.md i evidencies/f1-revisio-2026-12-18.md. No s'atribueixen proves ni aportacions individuals no acreditades.

Les funcionalitats completes del candidat s'integraran a les fites F2–F4. La release v1.0.0-aa1.2 es prepararà a F5. No s'ha modificat docs/decisions.md.

## F2 — 18/12/2026

| Issues | Estat | PR |
|---|---|---|
| TF-07, TF-08 | Autenticació i comptes implementats; proves pendents | #36 |
| TF-09–TF-12 | Projectes, tasques, comentaris i permisos implementats; proves pendents | #37 |
| TF-13, TF-14 | Prova HTTP i canvi preparats en commits separats; Red/Green i recorreguts pendents | #35 |

Les PR estan apilades en esborrany sobre F1 per la protecció de develop. No s'han fusionat. Quan F1 estigui integrada, reorientar-les per ordre a develop i revisar els diffs. El treball F2 es pot provar des de `features/tf-13-14-tdd-validacio`. F3 i F4 continuen pendents (documents, escriptura d'auditoria, HMAC i verificació). No s'ha modificat decisions.md.
