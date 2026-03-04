## DOCKER:

### DATABASE

* Import -> pull from git + start Docker then import:
```
docker exec -i includo-db mysql -u intec -pintec-123 includodb < backup.sql
```

* Export (end of day) -> push along with git (backup.sql):
```
docker exec includo-db mysqldump -u intec -pintec-123 includodb > backup.sql
```

---

### START

- Docker applicatie openen
- in terminal root:
```
    docker-compose up -d
```    
(eventueel 'net stop MySQL80' in powershell run as admin!)
- http://localhost

### STOP

- in terminal root:
```
    docker-compose down
```


------------------------------------------------------------------------------
Opmerkingen mee te geven aan gebruikers: 
  * officiële doelen beginnen met 'de leerling', de bijkomende doelen beginnen met ww (in enkelvoud)/naam llg
  * bij ontw doelen, T7 bevat de domeinen DO (dovencultuur) en VG (vlaamse gebarentaal). die blijven ook na 2030 behouden!
  * geen optie om username te wijzigen (ivm. logs)
  * GroeiVerslag is tussentijds rapport
    GroeiRapport is eind-van-het-jaar-rapport
  * Evaluaties gekoppeld aan het gekoppelde doel van de leerling, niet aan de leerling en niet aan een doel
  * Verschillende rollen, flow & permissions per rol
  * batch update (leerjaar of schooljaar) door Leerondersteuner, admin en Directuer
  * banner en logo gebruiker opslaan in frontend/src/assets/
  * Log export + track per kind in audit in kader van GDPR
  * paswoord wijzigen in 'contact'
  * Paswoord vergeten? contacteer admin, die doet in user-nav een 'reset pw'. Geeft code mee met user, die kan er 1 keer mee inloggen en dan bij contact-nav paswoord wijzigen
  * Alle gegenereerde rapporten en zip's komen terecht in pc's Downloads map. (Of daar waar je hebt ingesteld dat je downloads terecht komen)
  * Verwijder leerling: enkel als de leerling het programma verlaat
--------------------------------------------------------------------------------


## Includo – Installatiegids

### Lokale omgeving opzetten  |  Versie 1.0  |  2026

### 1. Vereisten

**Zorg dat de volgende software geïnstalleerd is voordat je begint:**

* Java JDK	17	Vereist voor de Spring Boot backend
* Maven	3.9+	Ingebouwd in de meeste IDEs (IntelliJ, Eclipse)
* Node.js	20 LTS	Vereist voor de Angular frontend
* Angular CLI	18+	npm install -g @angular/cli
* MySQL	8.0+	Lokale databaseserver
* Git	Laatste versie	Voor het klonen van de repository

---

### 2. Database instellen

1. Open MySQL Workbench of een MySQL-client naar keuze.

2. Maak een nieuwe database aan:
    - CREATE DATABASE 'includodb'

3. Maak een gebruiker aan en geef rechten:
    - CREATE USER 'includo'@'localhost' IDENTIFIED BY 'jouw_wachtwoord';
    - GRANT ALL PRIVILEGES ON includo.* TO 'includo'@'localhost';
    - FLUSH PRIVILEGES;

De tabellen worden automatisch aangemaakt door Hibernate bij de eerste opstart (spring.jpa.hibernate.ddl-auto=update).

---

### 3. Backend opstarten

- 3.1 Repository klonen
```
   git clone https://github.com/jouw-repo/includo-backend.git
   cd includo-backend
```
- 3.2 Configuratie

Open src/main/resources/application.properties en pas de volgende waarden aan:

```
spring.datasource.url=jdbc:mysql://localhost:3306/includo
spring.datasource.username=includo
spring.datasource.password=jouw_wachtwoord
```

- 3.3 Bouwen en opstarten
```
mvn clean install
mvn spring-boot:run
```

De backend is bereikbaar op http://localhost:8080. Bij succesvolle opstart verschijnt er een Hibernate-log met de aangemaakte tabellen.

- 3.4 Initiële admingebruiker
  Aangemaakt door backend

---

### 4. Frontend opstarten

#### 4.1 Repository klonen

git
cd /Includo/frontend

#### 4.2 Afhankelijkheden installeren

```
npm install
```

#### 4.3 API URL configureren

- Open src/app/services/api.service.ts en controleer de baseUrl:
- private baseUrl = 'http://localhost:8080/api';


#### 4.4 Opstarten
```
npm start
```

De frontend is bereikbaar op http://localhost:4200. De browser opent automatisch.

---

### 5. Log in als ADMIN.

---

### 6. Er zijn sample-leerlingen en doelen aangemaakt bij opstart

U kunt het ODS-bestand aankopen bij de producent van Includo.
Bij herimporten blijven bestaande koppelingen tussen leerlingen en doelen bewaard.

---

### 7. Test alle functies en toepassingen van de app.
