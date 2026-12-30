# Estat actual del projecte TaskFlow — AA1.2
Actualització 29/12/2026 · Equip: Gisela Esteve i Emma Rosendo · Kali Linux / VS Code.

| Fita | Data prevista / evidència | Estat constatat |
|---|---|---|
| F1 | 11/12; validació 18/12 | Integrada; desviació registrada |
| F2 | 18/12; proves 18/12; integració 20–21/12 | Integrada (#35–37) |
| F3 | 23/12; validació 21/12 | Integrada (#39–41); develop acd3b16 |
| F4 TF-21/22 | Red ded1f9d, Green 3ca44a8, refactor a372d8b | Tècnicament verificat; PR #42 integrada el 22/12 |
| F4 TF-23/24 | 56c13b9, 21/12; MVP, persistència, RS05, regressions i Maven 12/12 | Tècnicament verificat; PR #43 integrada el 22/12 |
| F4 TF-25/26 | Documentació i matriu de vint indicadors | PR #44 i #45 integrades; TF-25 tancada, TF-26 pendent contrast humà individual |
| F5 TF-27–29 | Versió estable 30/12 | Branca release creada des de 85f2e9c; build preliminar documentada; pendent candidata, segon Linux i publicació |
| F6 TF-30 | 04/01/2027 23:59 | Pendent lliurament campus |

Issues #1–25 tancades; #26 roman oberta fins al contrast de les aportacions individuals. No es canvien fites per simular compliment. La invitació al professor ha estat confirmada verbalment per Gisela; accés efectiu final pendent de comprovació. GitHub registra aprovacions del compte erosnij a #31, #32, #33, #34, #35, #36, #37, #39, #40 i #41; no s'atribueix autoria de codi ni execució en altra màquina a partir d'aquest fet. Les PR #42–45 consten integrades a develop i aprovades pel compte erosnij; l'aprovació no acredita per si sola la resta d'aportacions.

Vegeu evidencies/f4-validacio-2026-12-21.md, docs/rubrica-aa12.md i docs/riscos-pendents.md. No s'ha creat ni modificat docs/decisions.md.

## Seguiment 26/12/2026
- [Registre IA amb vuit captures de converses](docs/registre-us-ia.pdf) i [índex de les 40 captures tècniques F4](evidencies/f4-captures/INDEX_CAPTURES.md). Documents incorporats a la branca de revisió, sense nova execució de proves.
- El commit develop verificat el 22/12 va ser 948fe8b. Reproducció en una altra màquina Linux, release i verificació de contribucions individuals encara pendents.
- TF-25 i TF-26 pendents de revisió i contrast humà. `docs/decisions.md` no s'ha creat ni modificat amb IA.

## Seguiment 29/12/2026
- PR #45 aprovada per erosnij i integrada a develop (`85f2e9c`). TF-25 tancada; el document `docs/decisions.md` està pendent de redacció humana per Emma segons la coordinació comunicada per Gisela. No s'ha creat ni modificat amb IA.
- TF-27: branca `release/1.0.0-aa1.2` creada; proposta de script de build i instruccions. [Nou captures preliminars](evidencies/f5-validacio.md) sobre `948fe8b` (Kali existent de Gisela, 12/12 proves, build i hashes correctes). No s'atribueix a Emma una build encara no executada.
- TF-28 i TF-29 continuen pendents. No hi ha etiqueta ni release publicada. No es declara reproducció independent.
