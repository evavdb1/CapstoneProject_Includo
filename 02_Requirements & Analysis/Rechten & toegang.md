# INCLUDO - USER PERMISSIONS
Role-Based Access Control (RBAC) + School-gebaseerde toegang

## Rollen

---

### ADMIN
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
v Toegang: alleen kinderen van hun toegewezen school
v Kinderen inschrijven/registreren (enkel in eigen school)
v Kinderen zoeken en bekijken (eigen school)
v Doelen toewijzen aan kinderen
v Custom doelen aanmaken (BD_XX_001)
v Evaluaties toevoegen
v Doelstatus bijwerken
v Opmerkingen/notities toevoegen
v Rapporten genereren
v IAC-documenten uploaden
v Kindgegevens bijwerken
x Geen toegang tot kinderen van andere scholen
x Geen schoolbeheer
x Geen gebruikersbeheer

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
v Toegang: alleen kinderen van hun toegewezen school
v Kinderen zoeken op naam (eigen school)
v Kindgegevens bekijken
v Toegewezen doelen bekijken
v Evaluaties bekijken
v Rapporten genereren/bekijken
x Geen toegang tot andere scholen
x Niets wijzigen
x Geen kinderen inschrijven
x Geen doelen toewijzen
x Geen custom doelen aanmaken
x Geen evaluaties toevoegen

---

#### CLB (CLB medewerker)
Deze rol is read‑only maar heeft toegang tot alle scholen:

**Rechten:**
v Toegang: alle scholen, alle kinderen
v Kinderen zoeken op naam (alle scholen)
v Kindgegevens bekijken
v Toegewezen doelen bekijken
v Evaluaties bekijken
v Rapporten genereren/bekijken
x Niets wijzigen
x Geen kinderen inschrijven
x Geen doelen toewijzen
x Geen custom doelen aanmaken
x Geen evaluaties toevoegen

---

## School toewijzing

ADMIN	            Geen school, alle kinderen
LEERONDERSTEUNER	Geen school, alle kinderen
CLB	                Geen school, alle kinderen
ZORGLEERKRACHT	    Moet school hebben,	Enkel eigen
LEERKRACHT	        Moet school hebben,	Enkel eigen
DIRECTEUR	        Moet school hebben,	Enkel eigen
SCHOOL	            Moet school hebben,	Enkel eigen

---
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

**Total: 7 roles, 2 access scopes, 2 permission levels (modify vs view-only)**