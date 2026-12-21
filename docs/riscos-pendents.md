# Riscos, desviacions i limitacions — 21/12/2026

Registre tècnic preparat amb IA per a revisió de l'equip. No substitueix ni anticipa el registre de decisions humanes. Estat de risc: obert a valoració, no acceptació atribuïda a l'equip.

| Risc / desviació | Situació i mitigació actual | Pendent / acció |
|---|---|---|
| Calendari | F1 prevista 11/12, validació 18/12; F2 validada 18/12, integracions 20–21/12 | Conservar dates originals i evidències, seguiment F4/F5 |
| Integració F4 | PR #42 i #43 encara obertes; documentació apilada | Revisió i merge en ordre, retarget a develop |
| Reproducció | Proves reals a Kali de Gisela; no segon entorn verificat | TF-28 clon net independent i registre SHA |
| Release | Build frontend i tests JUnit correctes, artefacte final encara no publicat | TF-27/29, build/ i tag |
| Transport i sessió | Ús localhost HTTP amb BCrypt i CSRF | No desplegar públicament; HTTPS i política de sessió de producció fora del laboratori |
| HMAC | Detecta alteració de bytes si clau intacta; antic PENDENT_F4 es rebutja | Protegir i conservar clau local; no xifrat, metadades no autenticades, rotació pendent |
| Fitxers | Tipus i mida, UUID privat, límit 10/tasca | PDF no analitzat íntegrament; no antimalware; límit local |
| Consistència | DB de negoci, auditoria i volum independents | No transacció distribuïda; possibles registres absents o fitxers orfes en fallades |
| Disponibilitat | Finestres de pressupost compartides, 429; unit i login verificats | Client pot consumir pressupost, no DDoS ni saturació general provats |
| Dades i secrets | Comptes ficticis, .env i storage locals | No publicar secrets; no auditoria exhaustiva d'historial ni restauració de backup |
| Evidència i autoria | Registre textual IA; aprovacions GitHub d'erosnij visibles | Captures/historial de xat, aportacions humanes identificables i registre de decisions exclusivament humà |
| Accés i lliurament | Invitació al professor confirmada per Gisela | Comprovar accés efectiu a release, lliurament al campus |
