# Traçabilitat AA1.1 → AA1.2
| Requisits | Fluxos DFD | STRIDE | RS | Control | Prova prevista | Evidència real |
|---|---|---|---|---|---|---|
| R01,R02,R03,R06,R07 | F18,F19,F25,F26,F27 | AM06 Information Disclosure | RS01 | Pertinença i permisos | Consulta autoritzada i denegada, proves-f2.py/proves-f3.py | Validat F2/F3: 200, 401/403 |
| R01,R04,R06,R07 | F2B01,F2B03,F2B04,F2B06,F2B10,F2B11,F2B12,F2B17 | AM07 Information Disclosure | RS01 | Descàrrega autenticada i autoritzada | Descàrrega titular i denegació a membre extern/admin | Validat F3: 200 amb bytes idèntics, 403 i accés directe 404 |
| R01,R02,R06,R07 | F14,F22,F35,F2A01,F2A02,F2A03,F2A06,F2A14 | AM10 Elevation of Privilege | RS01 | Regles d'estat i rol | RulesTest i proves-f2.py/proves-f3.py | Validat F2/F3: 3 proves JUnit i transicions 200/403 |

Nous fluxos: F37 P2→D7 inici de sessió fallit; F38 P3→D7 canvi d'estat; F39 P5→D7 eliminació de document. D7 base interna separada. F2A15 P3.4→D7 i F2B19 P5.4→D7. D1–D5 base d'aplicació, D6 volum privat.

Evidències: `evidencies/f2-revisio-2026-12-18.md` i `evidencies/f3-revisio-2026-12-21.md`. La cobertura correspon als casos provats; F4 ha completat la verificació tècnica local, pendent de revisió i reproducció independent.

## Controls complementaris i regressió F4
| Control | Requisits / component | Prova i evidència real | Límit |
|---|---|---|---|
| Autorització AM06, AM07, AM10 | RS01 / fluxos anteriors | 56c13b9: F2/F3, 401/403/404 esperats, 200 autoritzat; 3 RulesTest | No és cobertura exhaustiva |
| Validació i fitxers | R04, RS02/RS03, P5–D6 | F3: 400/413, límits i UUID; F4: regressió a 56c13b9 | PDF només comprovació inicial |
| Sessió, BCrypt, CSRF | R01, RS04, P2 | F2/TDD HTTP i F3; 401/403; regressió 56c13b9 | HTTP local, no HTTPS desplegat |
| Integritat HMAC | R04/R07, P5–D6; control complementari AM07 | Red ded1f9d: alterat 200; Green 3ca44a8 i final 56c13b9: 409; originals 200, 5 DocumentIntegrityTest; UI missatge i restauració | No xifrat ni autenticació de metadades |
| Registre i persistència | R07, D1–D7 | 56c13b9: APP, AUDIT I FITXER VERIFICATS; dos esdeveniments idèntics | No atomicitat distribuïda ni backup provat |
| Disponibilitat | RS05, entrada HTTP i P2 | docs/proves-rs05.md: 20/30s, 429 i recuperació; 4 RequestBudgetTest. | General 300/10s unitari; no assaig general de saturació |

Evidència F4: evidencies/f4-validacio-2026-12-21.md. No s'afegeixen identificadors d'amenaces inventats. 
