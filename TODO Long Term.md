CSS & HTML touch ups:

* Start only backend and database:
```
docker-compose up -d database backend
``` 

* Run the frontend locally:
```
npm install
npm start
```

* Access the app at

http://localhost:4200

* !!  after UI touch up:
```
docker-compose up -d --build frontend
```
Ctrl + Shift + R to refresh localhost

---

## SMALL

ma & di & woe
- screenshots voor klant + presentatie (! keuzemenu's laten zien)
- presentatie maken (backend uitleggen, security & JWT, Docker, frontend tonen, waarom angular standalone components (vs. NGModules))
- user manual (5 permission levels) 
- database vullen
- overlopen documentatie
- software klaar presentatie

---

## EXTRA SECURITY 
 (check with senior dev)

* **Production Security**
- SecurityConfig:
  * corsConfigurationSource (adjust frontend origins)
  * enable frame options (L179)
- Move JWT secret to environment variables
- Account lockout after failed attempts

* **Data Privacy (GDPR)**
- Data retention policies (wettelijke restricties en vereisten user & child data, cfr. legal department)
- (ok) Export child data (GDPR right) 
- (ok) Delete child data (GDPR right to be forgotten)

---

## ADDITIONS

* **Leerplan Doelen** toevoegen (verfijning minimumdoelen, afzonderlijk per koepel)
    - Gemeenschapsonderwijs
    - Katholiek Onderwijs
    - OVSG

=> 2de Ods-file, 3 tabs en 3 imports toevoegen aan UI nav-card 'Doelen Importeren'

https://pro.g-o.be/themas/leerplannen/basisonderwijs/nieuw-leerplan-basisonderwijs/#anch-33f-download-het-leerplan

* **Uploads** ruimte in Beginsituatie leerling met verslagen van externen/ contextschets leerling:
    - logopedie
    - psycholoog
    - pediater
    - politie
    - ...

* **Field 'Type'** toevoegen aan backend - frontend (BA, 2, 3, 4, 5, 6, 7, 9)

* **Component Children** Toevoegen Tabs in detail in kader richtlijnen
    - (TAB 'Overzicht')
    - TAB 'Beginsituatie' (schets van context van de leerling)
    - (TAB 'Doelen')
    - TAB 'Aanpak' (taakverdeling zorgteam voor deze leerling) 
    - (TAB 'Evaluatie')
    - (TAB 'Rapporten')

* Toevoegen pdca-cirkel @ inlogscherm, bij IAC Tracking systeem (Plan Do Check Act - Handelingsplanmatig werken)

* Toevoegen bericht tracking (wie, wat en wanneer wordt geregistreerd obv ingelogde user)

* Back-up organiseren (ism. IT-department)
