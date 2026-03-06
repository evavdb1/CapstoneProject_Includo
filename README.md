### DOCKER

* Clone repository from github in IDE
```
   git clone https://github.com/jouw-repo/Includo.git
   cd Includo
```

* Docker desktop applicatie openen

* Terminal IDE:
```
    docker-compose up -d
```    

* indien nodig MySQL stopzetten (powershell run as admin!)
```
    net stop MySQL80
```

* ga naar

http://localhost

* Afsluiten in terminal IDE:
```
    docker-compose down
```

---

* (indien nodig) Import database
```
 Get-Content backup.sql | docker exec -i includo-db mysql -u intec -pintec-123 includodb
```

* (indien nodig) Export database (backup.sql), push along with git:
```
docker exec includo-db mysqldump -u intec -pintec-123 includodb > backup.sql
```

---

### No Docker

#### Vereisten

**Zorg dat de volgende software geïnstalleerd is voordat je begint:**

* Java JDK	17	Vereist voor de Spring Boot backend
* Maven	3.9+	Ingebouwd in de meeste IDEs (IntelliJ, Eclipse)
* Node.js	20 LTS	Vereist voor de Angular frontend
* Angular CLI	18+	npm install -g @angular/cli
* MySQL	8.0+	Lokale databaseserver
* Git	Laatste versie	Voor het klonen van de repository

---

#### Database instellen

1. Open MySQL Workbench of een MySQL-client naar keuze.

2. Maak een nieuwe database aan:
    - CREATE DATABASE 'includodb'

3. Maak een gebruiker aan en geef rechten:
    - CREATE USER 'includo'@'localhost' IDENTIFIED BY 'jouw_wachtwoord';
    - GRANT ALL PRIVILEGES ON includo.* TO 'includo'@'localhost';
    - FLUSH PRIVILEGES;

De tabellen worden automatisch aangemaakt door Hibernate bij de eerste opstart (spring.jpa.hibernate.ddl-auto=update).

---

#### Backend opstarten

1. Clone Repository
```
   git clone https://github.com/jouw-repo/Includo.git
   cd Includo
```

2. Configuratie
Open src/main/resources/application.properties en pas de volgende waarden aan:

```
spring.datasource.url=jdbc:mysql://localhost:3306/includo
spring.datasource.username=includo
spring.datasource.password=jouw_wachtwoord
```

3. Bouwen en opstarten
```
mvn clean install
mvn spring-boot:run
```

4. De backend is bereikbaar op 
http://localhost:8080. 

Bij succesvolle opstart verschijnt er een Hibernate-log met de aangemaakte tabellen.

---

#### Frontend opstarten

1. Afhankelijkheden installeren
```
npm install
```

2. Opstarten
```
npm start
```

3. De frontend is bereikbaar op
http://localhost:4200 

---

#### Log in als ADMIN.

---

#### Er zijn sample-leerlingen en doelen aangemaakt bij opstart

U kunt het ODS-bestand aankopen bij de producent van Includo.
Bij herimporten blijven bestaande koppelingen tussen leerlingen en doelen bewaard.

---

#### Test alle functies en toepassingen van de app.
