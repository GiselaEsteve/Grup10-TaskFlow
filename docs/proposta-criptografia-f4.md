# TF-19 — Proposta de control criptogràfic de negoci (pendent d'acord)

Data: 21/12/2026. Alternativa proposada a l'equip: integritat i autenticitat dels bytes dels documents de negoci amb HMAC-SHA-256 (ja present al candidat ZIP, però no implementat en aquesta fita).

| Alternativa | Propietat i límit |
|---|---|
| SHA-256 sense clau | Detecta canvis accidentals però algú amb accés a fitxer i hash pot recalcular-lo. |
| HMAC-SHA-256 | Autentica els bytes amb clau secreta separada; no aporta confidencialitat ni impedeix esborrar fitxers. |
| Xifrat AEAD | Confidencialitat i autenticitat, però canvia l'emmagatzematge, gestió de clau i format. |
| Signatura digital | Autenticació pública, gestió de clau asimètrica addicional; no necessària per l'entorn local proposat. |

Proposta: Java JCA `javax.crypto.Mac`, `HmacSHA256`, clau aleatòria de 32 bytes de l'entorn, `MessageDigest.isEqual` en la comparació. No imprimir ni versionar clau. En F4 calcular etiqueta en càrrega i verificar abans de descàrrega, rebutjar etiqueta no vàlida; etiqueta antiga `PENDENT_F4` no es considera autenticada. Canvis de clau invaliden etiquetes; atac amb clau compromesa queda fora de la garantia; no és xifrat, no garanteix disponibilitat ni vincula metadades o identitat de fitxer. Cal provar bytes vàlids, bytes alterats, etiqueta/clau errònies, i HTTP 409 sense contingut en cas d'integritat fallida.

**Pendent:** Gisela i Emma han de valorar les alternatives i confirmar l'acord real abans de codificar F4. Aquesta és una proposta d'IA, no un acord existent. L'equip redactarà la decisió a docs/decisions.md.
