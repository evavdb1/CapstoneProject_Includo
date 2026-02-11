# SRS – Includo 

## Inleiding

### Doel van dit document
Dit Software Requirements Specification (SRS) document beschrijft alle functionele en niet‑functionele vereisten van Includo, een GDPR‑conforme applicatie voor het beheren van kinderen, doelen, evaluaties en rapporten binnen het lager onderwijs.

### Scope

Includo ondersteunt:
- Gebruikersbeheer en rollen
- School toewijzing
- Doelenbeheer (overheid + custom)
- Kindbeheer
- Doeltoewijzing
- Evaluaties
- Rapportgeneratie
- Batch‑operaties
- Audit logging
- Veilige opslag van IAC‑documenten

Technische context:
- Java 17, Spring Boot 3.2.2
- Package: org.evavdb1.includo
- H2 (development), MySQL (productie)
- JWT authenticatie
- Flyway migraties
- MapStruct voor DTO‑mapping

### Definities

* GC – Leerdoelen
* Tx – Ontwikkelingsdoelen
* BD – Bijkomend Doel (custom)
* RBAC – Role‑Based Access Control

---

## Overzicht van het systeem

Includo is een backend‑first systeem dat gebruikers toelaat om per kind doelen toe te wijzen, evaluaties toe te voegen, rapporten te genereren en alle acties te auditen. 
De applicatie werkt volgens het principe één kind tegelijk, zo blijft de focus op het kind behouden.

---

## Gebruikersrollen & Rechten

- ADMIN	Volledige toegang, gebruikersbeheer, import leerdoelen, batch updates
- ZORGLEERKRACHT Kindbeheer, doelen toewijzen, evalueren, custom doelen maken
- LEERKRACHT Idem als zorgleerkracht, enkel eigen school
- LEERONDERSTEUNER Idem als zorgleerkracht, enkel eigen school
- DIRECTEUR	Alleen lezen, enkel eigen school
- CLB Alleen lezen
- SCHOOL Alleen lezen, enkel eigen

---

## Functionele vereisten

### Authenticatie & Gebruikersbeheer
- Inloggen via JWT
- Wachtwoord hashing (BCrypt)
- Laatste login bijhouden
- Audit trail voor elke toegang tot een kinddossier
- RBAC op alle endpoints

### Doelenbeheer
- Opslag van overheidsgroepen (GC4, GC6, later GC2, GCK)
- Opslag van ontwikkelingsdoelen 
- Aanmaken van custom doelen (BD_XX_001)
- Zoeken/filteren op domein, subdomein, type, bron, tekst
- Import via Excel (ADMIN)
- Activeren/deactiveren van doelen

### Kindbeheer
- Kind-ID: C-YYYY-NNNN
- Opslag van persoonsgegevens, schoolinfo, IAC-document
- Zoeken op naam, ID, school
- Kindprofiel met doelen, evaluaties, opmerkingen, events
- Rapportgeneratie

### Doeltoewijzing
- Doelen toewijzen aan één kind tegelijk
- Prioriteit, streefdatum, notities
- Statusbeheer (NOT_STARTED → ACHIEVED, …)
- Automatisch achieved‑datum
- Audit logging

### Evaluaties
- Evaluatie koppelen aan child‑goal
- Commentaar, datum, type, progressieniveau
- Evaluatiegeschiedenis met filters
- Audit logging

### Rapporten
- PDF‑generatie
- Selecteerbare onderdelen
- Eindrapport bevat alles
- Download + e‑mail naar ouder
- Logging wie rapport genereerde

### Batch‑operaties
- Schooljaar update
- Groepsupdate van leerjaar

---

## niet‑functionele vereisten
 
### Veiligheid
- GDPR‑conform
- JWT
- BCrypt
- Toegangslogs
- Veilige opslag van IAC‑documenten

### Performantie
- Geïndexeerde zoekopdrachten
- Snelle PDF‑generatie

### Onderhoudbaarheid
- Geen Lombok
- MapStruct
- Duidelijke lagenstructuur

---

## Toekomstige mogelijke uitbreidingen

- GC2 en GCK (2de leerjaar en kleuters)
