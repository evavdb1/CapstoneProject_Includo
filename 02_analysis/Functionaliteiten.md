## Includo – IAC Opvolging
### Functionele Documentatie - Versie 1.0  |  2026


#### 1. Inleiding

Includo is een webapplicatie voor het opvolgen van leerlingen met een IAC attest in het basisonderwijs. De applicatie ondersteunt de leercentra, scholeengroep en CLB bij het bijhouden van de leerdoelen, evaluaties en voortgangsrapporten per leerling.
De applicatie is opgebouwd als een REST API in Java (Spring Boot) met een Angular frontend. Toegang is beveiligd via JWT-authenticatie en rolgebaseerde permissies.

---
#### 2. Gebruikers en Rollen

De applicatie kent zeven gebruikersrollen met verschillende toegangsrechten:

* ADMIN – Volledige toegang tot alle functionaliteiten, inclusief gebruikers- en schoolbeheer, auditlogs en wachtwoordreset.
* LEERONDERSTEUNER – Leerlingbeheer, doelen, evaluaties, rapporten en batch-updates. Toegang tot alle scholen.
* ZORGLEERKRACHT – Kan leerlingen, doelen en evaluaties beheren binnen de eigen school.
* LEERKRACHT – Kan leerlingen, doelen en evaluaties beheren binnen de eigen school.
* DIRECTEUR – Leesrechten en toegang tot batchrapporten voor de eigen school.
* CLB – Leesrechten over alle scholen, geen bewerkingsrechten.
* SCHOOL – Leesrechten over eigen leerlingen.

---
#### 3. Leerlingbeheer

Het centrale onderdeel van de applicatie is het beheer van leerlingen met een IAC-dossier.

* **3.1 Leerlingenlijst**

    • Overzicht van alle actieve leerlingen, eventueel gefilterd op school.
    • Zoekfunctie op naam of leerling-ID (formaat LL-JJJJ-000x).
    • Visuele indicatie of er een IAC-document aanwezig is.
    • Archief: inactieve leerlingen kunnen worden opgezocht via hun leerling-ID.

* **3.2 Leerlingdetail**

Elke leerling heeft een detailpagina met vier tabbladen:
    • Overzicht – persoonlijke gegevens, IAC-status, naderende streefdatums van leerdoelen.
    • Doelen – toegewezen doelen met statusbeheer.
    • Evaluaties – evaluaties per doel, inline toe te voegen.
    • Rapporten – genereren van individuele PDF-rapporten.

* **3.3 Leerling aanmaken en bewerken**

    • Velden: voornaam, achternaam, geboortedatum, school, leerjaar, schooljaar, IAC-ontvangstdatum, contactgegevens ouder/voogd, notities.
    • IAC-document uploaden, downloaden en verwijderen (PDF).
    • Deactiveren (soft delete) en reactiveren van leerlingen.

* **3.4 Batchbewerkingen**

    • Meerdere leerlingen tegelijk updaten: schooljaar of leerjaar.
    • Beschikbaar voor ADMIN, LEERONDERSTEUNER en DIRECTEUR.

---
#### 4. Doelenbeheer

* **4.1 Doelencatalogus**

De catalogus bevat drie soorten doelen:

    • Leerdoelen (GC4/GC6) – Vlaamse overheidsdoelen, importeerbaar via ODS-bestand.
    • Ontwikkelingsdoelen (T-prefix) – Ontwikkelingsdoelen uit de doelencatalogus.
    • Bijkomende doelen (BD-prefix) – Zelf geformuleerde doelen van de gebruiker.

De catalogus biedt filteropties per domein, subdomein, trefwoord en doel-ID. Paginering is voorzien per 20 doelen.

* **4.2 Bijkomende doelen aanmaken en bewerken**

    • Beschikbaar voor ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT en LEERKRACHT.
    • Velden: doelomschrijving, domein, subdomein (optioneel).
    • Maker of admin kunnen deze doelen bewerken.

* **4.3 Doelen toewijzen aan een leerling**

    • Zoeken via domein, subdomein, trefwoord of doel-ID.
    • Optionele streefdatum per toegewezen doel.
    • Inline aanmaken van een bijkomend doel en direct toewijzen.
    • Controle op dubbele toewijzing.

* **4.4 Statusbeheer**

Elk toegewezen doel heeft een status: Niet gestart, Bezig, Bereikt of Stopgezet. De status kan worden bijgewerkt via knoppen in de doelkaart.

---
#### 5. Evaluaties

Evaluaties worden per doel bijgehouden en zijn direct zichtbaar in de context van het doel.
    • Velden: opmerking (verplicht), datum, voortgangsniveau (1–5), evaluatietype (Formele evaluatie, Informele evaluatie, Test, Observatie).
    • Inline formulier onder het betreffende doel.
    • Evaluaties zijn gesorteerd op datum (meest recent eerst).
    • Verwijderen door de maker of een admin, geen wijziging mogelijk.

---
#### 6. Rapporten

* **6.1 Individueel voortgangsrapport (GroeiVerslag)**

    • PDF-rapport per leerling met geselecteerde evaluaties.
    • Filteropties: datumrange, specifieke evaluaties.
    • Optie om volledige doelomschrijving op te nemen.

* **6.2 Jaarlijks batchrapport (GroeiRapport - ZIP)**

    • Genereert voor alle leerlingen van een school in één keer een individueel PDF-rapport.
    • Resultaat is een gedownload ZIP-bestand.
    • Beschikbaar voor ADMIN, DIRECTEUR en LEERONDERSTEUNER.

---
#### 7. Schoolbeheer

Uitsluitend toegankelijk voor ADMIN.
    • Scholen aanmaken, bewerken, deactiveren en reactiveren.
    • Velden: naam, adres, telefoon, e-mail.
    • Inactieve scholen zijn zichtbaar via een toggle.

---
#### 8. Gebruikersbeheer

Uitsluitend toegankelijk voor ADMIN.
    • Gebruikers aanmaken met rol en schoolkoppeling.
    • Gegevens bewerken: naam, e-mail, rol, school.
    • Deactiveren en reactiveren van gebruikers.
    • Wachtwoord resetten: genereert een tijdelijk wachtwoord dat de admin doorgeeft.
    • Filtermogelijkheid op rol.

---
#### 9. Contact & Wachtwoord

    • Contactpagina met beheerdersinformatie (naam, e-mail, telefoon).
    • Elke gebruiker kan zelf zijn wachtwoord wijzigen via een beveiligd formulier (huidig wachtwoord vereist, minimum 8 tekens).

---
#### 10. Auditlogs

De applicatie houdt een volledige auditlog bij van alle gebruikersacties, conform GDPR-vereisten. Uitsluitend raadpleegbaar door ADMIN.
    • Registratie van: gebruiker, rol, actie, omschrijving, datum en tijdstip, betrokken leerling (indien van toepassing).
    • Filteropties: gebruikersnaam, actietype, datum, rol, kind-ID.
    • Export naar CSV voor rapportage.

---
#### 11. Doelen Importeren

    • ODS-bestand importeren met overheidsdoelen (GC4/GC6 en ontwikkelingsdoelen).
    • Bestaande koppelingen tussen leerlingen en doelen blijven bewaard bij herimporten.
    • Status van laatste import zichtbaar op de importpagina.
    • Uitsluitend beschikbaar voor ADMIN, éénamlige handeling bij ingebruikname applicatie.

---
#### 12. Technische Architectuur

    • Backend: Java 21, Spring Boot 3, Spring Security met JWT-authenticatie.
    • Frontend: Angular 18, standalone components, TypeScript.
    • Database: MySQL met JPA/Hibernate.
    • Bestandsopslag: lokale bestandsopslag voor IAC-documenten (PDF).
    • PDF-generatie: iText voor individuele rapporten en ZIP-batchrapporten.
    • Rolgebaseerde toegangscontrole op zowel endpoint- als serviceniveau.
