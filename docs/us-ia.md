# Ús d'IA agèntica

TaskFlow parteix d'un candidat de codi i documentació generat amb IA. L'equip manté la revisió, la integració i les comprovacions reals. `docs/decisions.md` ha de ser d'autoria humana.

## Registre — 18/12/2026

- Eina: ChatGPT amb connexió a GitHub.
- Tasques relacionades: TF-03, TF-04, TF-05.
- Prompt literal de l'usuària: «ya esta conectado, quiero que borres todo lo que no tenga relacion con el zip que te he pasado. porque ese es el proyecto bueno».
- Proposta executada: prendre `TaskFlow_AA1.2_Codi(2).zip` com a referència, revisar les branques existents i substituir els esquemes SQL i els DFD obsolets. Conservar les issues, les fites, les etiquetes i l'historial.
- Verificació: comparació del contingut recuperat de GitHub amb el ZIP; coincidència dels tres fitxers SQL, la traçabilitat, el model de dades i els dos DFD.
- Referències: TF-03 `eb4d7ea`, TF-04 `7c07f68`, TF-05 `76f73a0`.
- Límit: no s'han executat proves SQL, HTTP ni d'integració en aquesta operació; la revisió humana resta pendent. Les proves antigues retirades s'hauran de substituir per proves defensives compatibles amb l'esquema actual.
