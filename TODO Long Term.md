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

-za touch ups UI
-za vermelden wat niet ingevuld bij error (new user)
-ma presentatie maken (backend uitleggen, security & JWT, Docker, frontend tonen, waarom angular standalone components (vs. NGModules))
-di database vullen
-di screenshots voor klant + presentatie (! keuzemenu's laten zien)

---

## END

- start-up in README
- Backup strategy documentation
- Dockerfile for backend
- Docker Compose (backend + MySQL)
- User manual
- Admin manual

---

## EXTRA SECURITY

* **Production Security**
- SecurityConfig:
  * corsConfigurationSource (adjust frontend origins)
  * enable frame options (L179)
- Move JWT secret to environment variables
- Account lockout after failed attempts

* **Data Privacy (GDPR)**
- Data retention policies
- Export child data (GDPR right)
- Delete child data (GDPR right to be forgotten)
- Consent tracking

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
    - (TAB 'overzicht')
    - TAB 'Beginsituatie' (schets van context van de leerling)
    - (TAB 'Doelen')
    - TAB 'Aanpak' (taakverdeling zorgteam voor deze leerling) 
    - (TAB 'Evaluatie')

* Toevoegen pdca-cirkel @ inlogscherm, bij IAC Tracking systeem