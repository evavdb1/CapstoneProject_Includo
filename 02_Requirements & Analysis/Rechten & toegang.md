# INCLUDO - USER PERMISSIONS
Role-Based Access Control (RBAC) + School-gebaseerde toegang

## Rollen

---
#### ADMIN
- Kan alles uitvoeren
- Toegang: alle scholen, alle kinderen
- Importeren van overheidsdoelen via Excel
- Scholen beheren (toevoegen, wijzigen, verwijderen)
- Gebruikers beheren (toevoegen, wijzigen, verwijderen, koppelen aan scholen)
- Alle functies hieronder

---
#### ZORGLEERKRACHT
#### LEERKRACHT
Deze 2 rollen kunnen gegevens wijzigen, maar alleen binnen hun toegewezen school:

**Rechten:**
- Toegang: alleen kinderen van hun toegewezen school
- Kinderen inschrijven/registreren (enkel in eigen school)
- Kinderen zoeken en bekijken (eigen school)
- Doelen toewijzen aan kinderen
- Custom doelen aanmaken (BD_XX_001)
- Evaluaties toevoegen
- Doelstatus bijwerken
- Opmerkingen/notities toevoegen
- Rapporten genereren
- IAC-documenten uploaden
- Kindgegevens bijwerken
- Geen toegang tot kinderen van andere scholen
- Geen schoolbeheer
- Geen gebruikersbeheer

---
#### LEERONDERSTEUNER
Deze rol kan gegevens wijzigen in alle scholen:

**Rechten:**
v Toegang: alle scholen, alle kinderen
v Kinderen inschrijven (in elke school)
v Kinderen zoeken en bekijken (alle scholen)
v Doelen toewijzen
v Custom doelen aanmaken (BD_XX_001)
v Evaluaties toevoegen
v Doelstatus bijwerken
v Opmerkingen/notities toevoegen
v Rapporten genereren

---
#### DIRECTEUR (School directeur)
#### SCHOOL (School medewerker)
Deze 2 rollen zijn read‑only en zien enkel hun toegewezen school:

**Rechten:**
- Toegang: alleen kinderen van hun toegewezen school
- Kinderen zoeken op naam (eigen school)
- Kindgegevens bekijken
- Toegewezen doelen bekijken
- Evaluaties bekijken
- Rapporten genereren/bekijken
- Geen toegang tot andere scholen
- Niets wijzigen
- Geen kinderen inschrijven
- Geen doelen toewijzen
- Geen custom doelen aanmaken
- Geen evaluaties toevoegen

---
#### CLB (CLB medewerker)
Deze rol is read‑only maar heeft toegang tot alle scholen:

**Rechten:**
- Toegang: alle scholen, alle kinderen
- Kinderen zoeken op naam (alle scholen)
- Kindgegevens bekijken
- Toegewezen doelen bekijken
- Evaluaties bekijken
- Rapporten genereren/bekijken
- Niets wijzigen
- Geen kinderen inschrijven
- Geen doelen toewijzen
- Geen custom doelen aanmaken
- Geen evaluaties toevoegen

---

## School toewijzing

* ADMIN geen school, alle kinderen
* LEERONDERSTEUNER geen school, alle kinderen
* CLB geen school, alle kinderen
* ZORGLEERKRACHT moet school hebben,	enkel eigen lln
* LEERKRACHT moet school hebben, enkel eigen lln
* DIRECTEUR moet school hebben,	enkel eigen lln
* SCHOOL moet school hebben, enkel eigen lln

---

## Rechtenmatrix

| Actie | ADMIN | LEERONDER-<br>STEUNER | ZORG-<br>LEERKRACHT | LEER-<br>KRACHT | DIRECTEUR | CLB | SCHOOL |
|-------|-------|------------------------|----------------------|-----------------|-----------|-----|--------|
| **Toegang** | Alle scholen | Alle scholen | Eigen school | Eigen school | Eigen school | Alle scholen | Eigen school |
| Scholen beheren | v | x | x | x | x | x | x |
| Gebruikers beheren | v | x | x | x | x | x | x |
| Overheidsdoelen importeren | v | x | x | x | x | x | x |
| Kinderen inschrijven | v | v | v | v | x | x | x |
| Kinderen zoeken | v | v | v | v | v | v | v |
| Kindgegevens bekijken | v | v | v | v | v | v | v |
| Kindgegevens wijzigen | v | v | v | v | x | x | x |
| Doelen toewijzen | v | v | v | v | x | x | x |
| Custom doelen aanmaken | v | v | v | v | x | x | x |
| Evaluaties toevoegen | v | v | v | v | x | x | x |
| Doelstatus bijwerken | v | v | v | v | x | x | x |
| Rapporten genereren | v | v | v | v | v | v | v |
| Audit logs bekijken | v | x | x | x | x | x | x |


---

**Totaal: 7 rollen, 2 toegangsniveaus, 2 machtigingsniveaus (modify vs view-only)**