Beste Hilal,

Bij deze het voorstel voor mijn eindwerk:

Een applicatie die zorgteamleden in het (lager) onderwijs ondersteunt
bij het plannen, opvolgen en evalueren van individuele leertrajecten.
Het idee is geïnspireerd door mijn zus, die een zorgleerkracht is en
de nood aan een dergelijk platform ervaart. Er is al een bestaande app
'Integrado' maar die is niet helemaal afdoende noch beschikbaar voor
alle leerkrachten.
Er bestaat vandaag nog geen database waarin alle leerdoelen
beschikbaar zijn, die moet ik dus zelf samenstellen. Een leuke
uitbreiding data en analyse.

Het wordt een webapplicatie met bijhorende database waarin alle
relevante onderwijsdoelen (zoals minimumdoelen, eindtermen en
ontwikkelingsdoelen) overzichtelijk worden weergegeven;
leerkrachten per kind gepersonaliseerde IAC-doelen kunnen kiezen en opvolgen;
rapportages en evaluaties per leerling mogelijk zijn.

---
## Schets van de context:
"In Vlaanderen krijgen leerlingen met specifieke onderwijsbehoeften
een Individueel Aangepast Curriculum (IAC) wanneer ze het
gemeenschappelijk leerprogramma (GC) niet volledig kunnen volgen.
Een IAC-verslag van het CLB geeft de leerling recht op een curriculum
met aangepaste leerdoelen op maat van zijn of haar noden.
Vandaag ontbreekt een centraal, gebruiksvriendelijk platform waarop
leerkrachten de onderwijs- en ontwikkelingsdoelen voor IAC kunnen
raadplegen, selecteren en koppelen aan individuele leerlingen.
Dit maakt het proces moeilijker dan nodig en weegt op de workload van
de leerkracht."

---
## TECHNISCH:

### Doel van de applicatie
Een webgebaseerde applicatie waarmee leerkrachten en zorgleerkrachten:
onderwijs- en ontwikkelingsdoelen kunnen raadplegen;
per leerling met een Individueel Aangepast Curriculum (IAC) doelen kunnen selecteren;
de voortgang en evaluatie van deze doelen kunnen opvolgen.


### Architectuur (globaal)
Frontend (presentatielaag)
	Webinterface voor leerkrachten
	Overzicht van leerlingen, doelen en evaluaties

Backend (logica & API)
	Java-gebaseerde REST API
	Beheert businesslogica (IAC-koppelingen, evaluaties, rollen)

Database (persistente laag)
	Relationele database voor gebruikers, leerlingen en leerdoelen


### Technologiekeuze
Backend		Java
		Spring Boot (REST API)
		JPA / Hibernate (ORM)

Frontend	HTML, CSS, JavaScript

Database	MySQL 

Authenticatie	Rollen: Leerkracht – Zorgleerkracht – Admin
		Login via Spring Security (basis)


### Datamodel (kernentiteiten)

**USER**
id
naam
e-mail
rol

**LEERLING**
id
naam
geboortedatum
type curriculum (GC / IAC)
schooljaar

**LEERDOEL**
id
titel
beschrijving
domein (bv. taal, wiskunde, zelfredzaamheid)
bron (eindterm / ontwikkelingsdoel / onderwijsdoel)

**IAC_DOEL** (koppeltabel)
id
leerling_id
leerdoel_id
startdatum
status (actief / behaald / stopgezet)

**EVALUATIE**
id
iac_doel_id
datum
observatie
score of voortgang


### Functionele vereisten (kernfunctionaliteiten)
Gebruikers kunnen inloggen
Leerkrachten kunnen:
	leerlingen aanmaken en beheren	
	leerdoelen filteren (per domein of type)
	leerdoelen koppelen aan een leerling met IAC
	voortgang en evaluaties registreren
	Overzicht per leerling van actieve en behaalde doelen


### Niet-functionele vereisten
Gebruiksvriendelijke interface (gericht op onderwijscontext)
Gegevensbescherming (GDPR-bewust: minimale persoonsgegevens)
Uitbreidbaar datamodel (nieuwe doelen, nieuwe schooljaren)


### Afbakening (bewust beperkt voor eindwerk)
Niet inbegrepen:
Integratie met bestaande platforms (bv. Smartschool, Integrado)
Automatische rapportgeneratie
Ouders
---

