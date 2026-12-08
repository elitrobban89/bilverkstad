# Bilverkstad

Inlämningsuppgift 3 (LR6–LR8) i kursen *Utveckling mot databaser*: JPA-CRUD med Hibernate 7 mot MySQL.

Uppgiften beskriver ett gym med instruktörer och pass. Jag använder ett eget case med samma upplägg, en bilverkstad:

| Uppgiften | Bilverkstaden | Relation |
|---|---|---|
| `gymdb` | `bilverkstad` | databasen |
| `instructor` | `mekaniker` | en mekaniker har många verkstadstider |
| `workout_class` | `verkstadstid` | en tid (t.ex. "Däckbyte, måndag 13:00") med plats för `max_bilar` bilar |
| `max_spots` | `max_bilar` | `CHECK (max_bilar > 0)` |
| `WorkoutClassRepository` | `VerkstadstidRepository` | `findByWeekday` heter `findByVeckodag` |

Databasen innehåller också verkstadens tidigare tabeller (ägare, bilar, bilmodeller och service).

## Teknik

| | |
|---|---|
| Språk | Java 27 |
| Databas | MySQL i Docker |
| ORM | Jakarta Persistence (JPA) med Hibernate 7.4 |
| Anslutningspool | HikariCP (via `hibernate-hikaricp`) |
| SQL-generering | JPA Buddy (plugin i IntelliJ) |
| Bygg | Maven |

## Kom igång

Inga lösenord finns i repot. De ligger i två lokala filer som git ignorerar, och repot har en exempelfil för varje:

| Exempelfil (i repot) | Kopiera till (ignoreras av git) | Används av |
|---|---|---|
| `.env.example` | `.env` | `docker compose` (root- och applösenord) |
| `src/main/resources/hibernate.properties.example` | `src/main/resources/hibernate.properties` | Hibernate (appens användare och lösenord) |

1. **Starta MySQL** i Docker på port 3306: skapa `.env` från exemplet och kör `docker compose up -d`, eller använd en befintlig MySQL-container.
2. **Bygg databasen:** kör `sql/create.sql` som root, till exempel i IntelliJ (högerklicka på filen → **Run 'create.sql'**). Skriptet tar bort databasen om den finns, skapar den på nytt och lägger in testdata, så det går att köra hur många gånger som helst.
3. **Skapa en användare för appen** (en gång):
   ```sql
   CREATE USER 'bilverkstad'@'%' IDENTIFIED BY '<lösenord>';
   GRANT ALL PRIVILEGES ON bilverkstad.* TO 'bilverkstad'@'%';
   ```
4. **Ange inloggningen:** kopiera `hibernate.properties.example` till `hibernate.properties` och skriv in samma lösenord.
5. **Kör appen:** öppna `Main.java` och klicka på den gröna pilen bredvid `main`.

Hibernate ändrar aldrig tabellerna (`schema-generation.database.action = none`). Databasen byggs bara av `create.sql`.

## Databasen

```mermaid
erDiagram
    MEKANIKER ||--o{ VERKSTADSTID : "har"
    MEKANIKER {
        int mekaniker_id PK
        varchar namn
        varchar telefon
    }
    VERKSTADSTID {
        int tid_id PK
        varchar namn
        varchar veckodag
        time starttid
        int max_bilar
        int mekaniker_id FK
    }
```

- `veckodag` har en `CHECK` som bara tillåter `MANDAG`–`SONDAG` (utan å, ä och ö, så att teckenkodningen inte ställer till det).
- `max_bilar` har `CHECK (max_bilar > 0)`.
- `mekaniker_id` är `NOT NULL` och en främmande nyckel, så en verkstadstid måste alltid ha en mekaniker som finns.
- Testdatan har tre mekaniker. Lisa Nord har inga verkstadstider, så fråga 4 nedan har något att hitta.

<details>
<summary>Verkstadens övriga tabeller</summary>

```mermaid
erDiagram
    AGARE ||--o{ BIL : "äger"
    BILMODELL ||--o{ BIL : "är av modell"
    BIL ||--o{ SERVICEBESOK : "har"
    SERVICETYP ||--o{ SERVICEBESOK : "är av typ"
```

- Märke, modell, motor och drivmedel ligger i `bilmodell`, inte i `bil`, eftersom de följer av modellvarianten och inte av regnumret (3NF).
- Priset kopieras till besöket, så gamla kvitton ändras inte när priserna höjs.

</details>

## SQL-kod: `sql/create.sql`

Jag försöker använda **JPA Buddy** för all SQL framöver. Jag skriver entiteten först och genererar sedan tabellen med **Generate DDL by Entities** (MySQL). Det som JPA Buddy inte får med, till exempel `CHECK`-villkor och testdata, lägger jag till för hand.

```sql
DROP DATABASE IF EXISTS bilverkstad;
CREATE DATABASE bilverkstad;
USE bilverkstad;

CREATE TABLE mekaniker (
                       mekaniker_id INT AUTO_INCREMENT PRIMARY KEY,
                       namn     VARCHAR(100) NOT NULL,
                       telefon  VARCHAR(20)
);

CREATE TABLE verkstadstid (
                           tid_id INT AUTO_INCREMENT PRIMARY KEY,
                           namn     VARCHAR(100) NOT NULL,
                           veckodag VARCHAR(10) NOT NULL CHECK (veckodag IN ('MANDAG','TISDAG','ONSDAG','TORSDAG','FREDAG','LORDAG','SONDAG')),
                           starttid TIME NOT NULL,
                           max_bilar INT NOT NULL CHECK (max_bilar > 0),
                           mekaniker_id INT NOT NULL,
                           FOREIGN KEY (mekaniker_id) REFERENCES mekaniker(mekaniker_id)
);

CREATE TABLE agare (
                       agare_id INT AUTO_INCREMENT PRIMARY KEY,
                       namn     VARCHAR(100) NOT NULL,
                       telefon  VARCHAR(20),
                       mejl     VARCHAR(100) UNIQUE
);

CREATE TABLE bokning
(
    agare_id INT NOT NULL,
    tid_id   INT NOT NULL,
    CONSTRAINT pk_bokning PRIMARY KEY (agare_id, tid_id)
);

ALTER TABLE bokning
    ADD CONSTRAINT fk_bokning_on_agare FOREIGN KEY (agare_id) REFERENCES agare (agare_id);

ALTER TABLE bokning
    ADD CONSTRAINT fk_bokning_on_verkstadstid FOREIGN KEY (tid_id) REFERENCES verkstadstid (tid_id);

CREATE TABLE bilmodell (
                           modell_id INT AUTO_INCREMENT PRIMARY KEY,
                           marke     VARCHAR(50) NOT NULL,
                           modell    VARCHAR(50) NOT NULL,
                           motorbeteckning VARCHAR(30) NOT NULL,
                           drivmedel VARCHAR(12) NOT NULL CHECK (drivmedel IN ('BENSIN', 'DIESEL', 'HYBRID', 'LADDHYBRID', 'EL')),
                           UNIQUE (marke, modell, motorbeteckning)
);

CREATE TABLE bil (
                     regnr     VARCHAR(10) PRIMARY KEY,
                     modell_id INT NOT NULL,
                     agare_id  INT NOT NULL,
                     arsmodell INT,
                     FOREIGN KEY (modell_id) REFERENCES bilmodell(modell_id),
                     FOREIGN KEY (agare_id)  REFERENCES agare(agare_id)
);

CREATE TABLE servicetyp (
                            servicetyp_id INT AUTO_INCREMENT PRIMARY KEY,
                            namn          VARCHAR(50) NOT NULL UNIQUE,
                            innehall      VARCHAR(500),
                            pris          DECIMAL(10,2) NOT NULL CHECK (pris >= 0)
);

CREATE TABLE servicebesok (
                              besok_id       INT AUTO_INCREMENT PRIMARY KEY,
                              regnr          VARCHAR(10) NOT NULL,
                              servicetyp_id  INT NOT NULL,
                              datum          DATE NOT NULL,
                              matarstallning INT,
                              pris           DECIMAL(10,2) NOT NULL CHECK (pris >= 0),
                              FOREIGN KEY (regnr)         REFERENCES bil(regnr),
                              FOREIGN KEY (servicetyp_id) REFERENCES servicetyp(servicetyp_id)
);

-- Testdata för de gamla tabellerna
INSERT INTO agare (namn, telefon, mejl) VALUES ('Anna Svensson', '070-123 45 67', 'anna@exempel.se');
INSERT INTO agare (namn, telefon, mejl) VALUES ('Erik Holm', '073-987 65 43', 'erik@exempel.se');
-- Sofia äger flera bilar
INSERT INTO agare (namn, telefon, mejl) VALUES ('Sofia Lindqvist', '076-555 12 34', 'sofia@exempel.se');

INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'V70', 'D4', 'DIESEL');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Toyota', 'Corolla', '1.8 Hybrid', 'HYBRID');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'S90', 'B5', 'BENSIN');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'V90', 'T4', 'BENSIN');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'EX60', 'P6', 'EL');
-- Samma modell, annan variant: V90 finns även som laddhybrid
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'V90', 'T8 Recharge', 'LADDHYBRID');
-- Fler Volvomodeller, så att samma modell finns med olika drivmedel
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'XC40', 'T4', 'BENSIN');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'XC40', 'T5 Recharge', 'LADDHYBRID');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'XC40', 'P8 Recharge', 'EL');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'C40', 'P8 Recharge', 'EL');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'XC60', 'D4', 'DIESEL');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'XC60', 'T8 Recharge', 'LADDHYBRID');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'XC90', 'D5', 'DIESEL');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'XC90', 'T8 Recharge', 'LADDHYBRID');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'V60', 'T6 Recharge', 'LADDHYBRID');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'S60', 'T8 Recharge', 'LADDHYBRID');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'V40', 'D2', 'DIESEL');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'EX30', 'Single Motor', 'EL');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'EX90', 'Twin Motor', 'EL');

INSERT INTO bil (regnr, modell_id, agare_id, arsmodell) VALUES ('ABC123', 1, 1, 2015);
INSERT INTO bil (regnr, modell_id, agare_id, arsmodell) VALUES ('DEF456', 2, 2, 2019);
INSERT INTO bil (regnr, modell_id, agare_id, arsmodell) VALUES ('SOF90S', 3, 3, 2022);
INSERT INTO bil (regnr, modell_id, agare_id, arsmodell) VALUES ('KLR42V', 4, 3, 2020);
INSERT INTO bil (regnr, modell_id, agare_id, arsmodell) VALUES ('ELX60E', 5, 3, 2026);

INSERT INTO servicetyp (namn, innehall, pris)
VALUES ('Basservice', 'Oljebyte, oljefilter, luftfilter, kontroll av bromsar och däck', 5000);
INSERT INTO servicetyp (namn, innehall, pris)
VALUES ('Underhållsservice', 'Basservice plus tändstift, kupéfilter och bromsvätska', 8500);
INSERT INTO servicetyp (namn, innehall, pris)
VALUES ('Elbilsservice', 'Kontroll av batteri och laddsystem, bromsar, däck, kupéfilter och programuppdatering', 5000);

-- Tidigare besök. Läggs sist, eftersom ett besök pekar på både bil och servicetyp.
-- EX60:n har varit inne på elbilsservice.
INSERT INTO servicebesok (regnr, servicetyp_id, datum, matarstallning, pris)
VALUES ('ELX60E', 3, DATE '2026-10-15', 1200, 5000);
-- V90:n: basservicen 2024 kostade 4 800 kr, eftersom priset var lägre då
INSERT INTO servicebesok (regnr, servicetyp_id, datum, matarstallning, pris)
VALUES ('KLR42V', 1, DATE '2024-06-12', 6100, 4800);
INSERT INTO servicebesok (regnr, servicetyp_id, datum, matarstallning, pris)
VALUES ('KLR42V', 2, DATE '2025-06-18', 7400, 8500);
-- S90:n
INSERT INTO servicebesok (regnr, servicetyp_id, datum, matarstallning, pris)
VALUES ('SOF90S', 1, DATE '2025-03-10', 3300, 5000);


-- Testdata för mekaniker och verkstadstider
-- Mekaniker. Lisa (id 3) har inga verkstadstider.
INSERT INTO mekaniker (namn, telefon) VALUES ('Johan Berg', '070-111 22 33');
INSERT INTO mekaniker (namn, telefon) VALUES ('Maria Ek', '072-444 55 66');
INSERT INTO mekaniker (namn, telefon) VALUES ('Lisa Nord', '076-777 88 99');

-- Verkstadstider. Tre på måndag, så sorteringen på starttid syns.
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, mekaniker_id) VALUES ('Däckbyte', 'MANDAG', '13:00:00', 6, 1);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, mekaniker_id) VALUES ('Oljebyte', 'MANDAG', '08:00:00', 4, 2);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, mekaniker_id) VALUES ('Basservice', 'ONSDAG', '09:00:00', 3, 1);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, mekaniker_id) VALUES ('Bromskontroll', 'FREDAG', '10:30:00', 2, 2);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, mekaniker_id) VALUES ('Hjulinställning', 'MANDAG', '10:00:00', 3, 1);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, mekaniker_id) VALUES ('Däckbyte', 'TISDAG', '08:00:00', 6, 1);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, mekaniker_id) VALUES ('AC-service', 'TISDAG', '13:00:00', 2, 2);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, mekaniker_id) VALUES ('Elbilsservice', 'TISDAG', '10:00:00', 2, 2);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, mekaniker_id) VALUES ('Felsökning', 'ONSDAG', '13:00:00', 2, 2);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, mekaniker_id) VALUES ('Oljebyte', 'TORSDAG', '08:00:00', 4, 1);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, mekaniker_id) VALUES ('Bromsbyte', 'TORSDAG', '11:00:00', 2, 2);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, mekaniker_id) VALUES ('Underhållsservice', 'TORSDAG', '13:30:00', 3, 1);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, mekaniker_id) VALUES ('Däckbyte', 'FREDAG', '08:00:00', 6, 1);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, mekaniker_id) VALUES ('Besiktningskontroll', 'LORDAG', '10:00:00', 4, 1);

-- Bokningar (VG). Läggs sist, eftersom en bokning pekar på både en ägare och en verkstadstid.
-- Däckbytet på måndag (tid 1) har tre bokningar, så "antal bokningar per tid" visar skillnad.
-- Sofia (ägare 3) har tre bilar och bokar tre olika tider.
INSERT INTO bokning (agare_id, tid_id) VALUES (1, 1);  -- Anna:  Däckbyte, måndag 13:00
INSERT INTO bokning (agare_id, tid_id) VALUES (1, 2);  -- Anna:  Oljebyte, måndag 08:00
INSERT INTO bokning (agare_id, tid_id) VALUES (2, 1);  -- Erik:  Däckbyte, måndag 13:00
INSERT INTO bokning (agare_id, tid_id) VALUES (2, 4);  -- Erik:  Bromskontroll, fredag 10:30
INSERT INTO bokning (agare_id, tid_id) VALUES (3, 1);  -- Sofia: Däckbyte, måndag 13:00
INSERT INTO bokning (agare_id, tid_id) VALUES (3, 3);  -- Sofia: Basservice, onsdag 09:00
INSERT INTO bokning (agare_id, tid_id) VALUES (3, 8);  -- Sofia: Elbilsservice, tisdag 10:00 (för EX60:n)
```

## SQL-frågor

Frågorna körs mot databasen som `sql/create.sql` skapar. Under varje fråga står svaret.

### 1. Verkstadstider en viss veckodag, sorterade på starttid

```sql
-- Hämta alla verkstadstider som ligger på måndagar.
-- ORDER BY starttid sorterar dem så att den tidigaste tiden kommer först.
SELECT tid_id, namn, veckodag, starttid, max_bilar
FROM verkstadstid
WHERE veckodag = 'MANDAG'   -- bara rader där veckodagen är måndag
ORDER BY starttid;          -- tidigast först
```

| tid_id | namn | veckodag | starttid | max_bilar |
|---|---|---|---|---|
| 2 | Oljebyte | MANDAG | 08:00:00 | 4 |
| 5 | Hjulinställning | MANDAG | 10:00:00 | 3 |
| 1 | Däckbyte | MANDAG | 13:00:00 | 6 |

### 2. Verkstadstider med mekanikerns namn (JOIN)

```sql
-- En verkstadstid sparar bara mekanikerns id, inte namnet.
-- JOIN kopplar ihop varje tid med raden i mekaniker som har samma id,
-- så att vi kan visa namnet i stället för ett nummer.
SELECT v.namn AS tid, v.veckodag, v.starttid, m.namn AS mekaniker
FROM verkstadstid v                               -- v är ett kort namn för verkstadstid
JOIN mekaniker m ON v.mekaniker_id = m.mekaniker_id  -- matcha tid och mekaniker på id
ORDER BY v.tid_id;
```

| tid | veckodag | starttid | mekaniker |
|---|---|---|---|
| Däckbyte | MANDAG | 13:00:00 | Johan Berg |
| Oljebyte | MANDAG | 08:00:00 | Maria Ek |
| Basservice | ONSDAG | 09:00:00 | Johan Berg |
| Bromskontroll | FREDAG | 10:30:00 | Maria Ek |
| Hjulinställning | MANDAG | 10:00:00 | Johan Berg |
| Däckbyte | TISDAG | 08:00:00 | Johan Berg |
| AC-service | TISDAG | 13:00:00 | Maria Ek |
| Elbilsservice | TISDAG | 10:00:00 | Maria Ek |
| Felsökning | ONSDAG | 13:00:00 | Maria Ek |
| Oljebyte | TORSDAG | 08:00:00 | Johan Berg |
| Bromsbyte | TORSDAG | 11:00:00 | Maria Ek |
| Underhållsservice | TORSDAG | 13:30:00 | Johan Berg |
| Däckbyte | FREDAG | 08:00:00 | Johan Berg |
| Besiktningskontroll | LORDAG | 10:00:00 | Johan Berg |

### 3. Antal verkstadstider per mekaniker (GROUP BY)

```sql
-- GROUP BY lägger alla tider som hör till samma mekaniker i en grupp.
-- COUNT(*) räknar hur många rader som finns i varje grupp.
SELECT m.namn AS mekaniker, COUNT(*) AS antal_tider
FROM mekaniker m
JOIN verkstadstid v ON v.mekaniker_id = m.mekaniker_id
GROUP BY m.mekaniker_id, m.namn   -- en grupp per mekaniker
ORDER BY m.namn;
```

| mekaniker | antal_tider |
|---|---|
| Johan Berg | 8 |
| Maria Ek | 6 |

### 4. Mekaniker utan verkstadstider (LEFT JOIN)

```sql
-- LEFT JOIN tar med alla mekaniker, även de som inte har någon tid.
-- För dem blir kolumnerna från verkstadstid tomma (NULL).
-- WHERE v.tid_id IS NULL behåller bara de mekanikerna.
SELECT m.mekaniker_id, m.namn, m.telefon
FROM mekaniker m
LEFT JOIN verkstadstid v ON v.mekaniker_id = m.mekaniker_id
WHERE v.tid_id IS NULL;   -- ingen matchande tid hittades
```

| mekaniker_id | namn | telefon |
|---|---|---|
| 3 | Lisa Nord | 076-777 88 99 |

### 5. Antal bokningar per verkstadstid (VG)

```sql
-- JOIN kopplar varje bokning till sin verkstadstid.
-- GROUP BY lägger alla bokningar på samma tid i en grupp, och COUNT(*) räknar dem.
-- Tider utan bokningar kommer inte med, eftersom JOIN bara behåller rader som matchar.
SELECT v.tid_id, v.namn, v.veckodag, v.starttid, COUNT(*) AS antal_bokningar
FROM verkstadstid v
JOIN bokning b ON b.tid_id = v.tid_id
GROUP BY v.tid_id, v.namn, v.veckodag, v.starttid   -- en grupp per verkstadstid
ORDER BY antal_bokningar DESC, v.tid_id;            -- flest bokningar först
```

| tid_id | namn | veckodag | starttid | antal_bokningar |
|---|---|---|---|---|
| 1 | Däckbyte | MANDAG | 13:00:00 | 3 |
| 2 | Oljebyte | MANDAG | 08:00:00 | 1 |
| 3 | Basservice | ONSDAG | 09:00:00 | 1 |
| 4 | Bromskontroll | FREDAG | 10:30:00 | 1 |
| 8 | Elbilsservice | TISDAG | 10:00:00 | 1 |

## Java-kod

Konfiguration, entiteter, repositoryt och `Main`. Koden är kommenterad så att varje del går att följa.

### Klasserna i korthet

| Klass | Vad den gör | Behöver |
|---|---|---|
| `Main` | Startar programmet. Den enda klassen som kan köras (har `main`). Skapar `EntityManagerFactory`, kör alla operationer och skriver ut resultatet. | – |
| `VerkstadstidRepository` | CRUD för verkstadstider: `create`, `findById`, `findAll`, `update`, `delete`, `findByVeckodag`. | `EntityManagerFactory` från `Main` |
| `AgareRepository` | Läser alla ägare, bokar en ägare på en tid (`boka`) och visar en ägares tider (`findTiderForAgare`). | `EntityManagerFactory` från `Main` |
| `Mekaniker` | En rad i tabellen `mekaniker`. Har många tider (`@OneToMany(mappedBy)`). | Registrerad i `persistence.xml` |
| `Verkstadstid` | En rad i tabellen `verkstadstid`. Hör till en mekaniker (`@ManyToOne`). | Registrerad i `persistence.xml` |
| `Agare` | En rad i tabellen `agare`. Bokar tider (`@ManyToMany` + `@JoinTable` = tabellen `bokning`). | Registrerad i `persistence.xml` |
| `Bilmodell`, `Servicetyp` | Rader i verkstadens äldre tabeller. Används inte av `Main`. | Registrerade i `persistence.xml` |

Kedjan är alltid densamma: `Main` skapar `EntityManagerFactory` → ett repository får den i konstruktorn → repositoryts metoder öppnar en `EntityManager` → Hibernate gör om entiteterna till SQL mot MySQL och tillbaka till objekt. Entiteterna och repositoryna är byggstenar utan `main`, så de körs alltid via `Main`.

### `src/main/resources/META-INF/persistence.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<persistence xmlns="https://jakarta.ee/xml/ns/persistence"
             xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
             xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence https://jakarta.ee/xml/ns/persistence/persistence_3_0.xsd"
             version="3.0">

    <persistence-unit name="bilverkstad">
        <!-- Entitetsklasserna. Hibernate letar inte upp dem själv, så alla måste stå här. -->
        <class>se.bilverkstad.model.Agare</class>
        <class>se.bilverkstad.model.Mekaniker</class>
        <class>se.bilverkstad.model.Verkstadstid</class>
        <class>se.bilverkstad.model.Bilmodell</class>
        <class>se.bilverkstad.model.Servicetyp</class>

        <properties>
            <!-- MySQL i Docker (se docker-compose.yml).
                 Användare och lösenord står inte här, utan i src/main/resources/hibernate.properties,
                 som git ignorerar. Kopiera hibernate.properties.example dit och fyll i. -->
            <property name="jakarta.persistence.jdbc.driver" value="com.mysql.cj.jdbc.Driver"/>
            <property name="jakarta.persistence.jdbc.url" value="jdbc:mysql://localhost:3306/bilverkstad"/>

            <!-- Anslutningspool med HikariCP: högst 5 anslutningar som återanvänds -->
            <property name="hibernate.connection.provider_class" value="hikaricp"/>
            <property name="hibernate.hikari.maximumPoolSize" value="5"/>
            <property name="hibernate.hikari.minimumIdle" value="1"/>

            <!-- Hibernate rör inte tabellerna. Databasen byggs med sql/create.sql. -->
            <property name="jakarta.persistence.schema-generation.database.action" value="none"/>

            <!-- Sätt till true om du vill se SQL:en som Hibernate kör -->
            <property name="hibernate.show_sql" value="true"/>
        </properties>
    </persistence-unit>
</persistence>
```

### `src/main/java/se/bilverkstad/model/Mekaniker.java`

```java
package se.bilverkstad.model;

import jakarta.persistence.*; // JPA-annoteringarna (@Entity, @Id, @Column ...)
import java.util.List;
import java.util.ArrayList;

// En mekaniker på verkstaden. Motsvarar Instructor i gymuppgiften.
@Entity                       // Hibernate: den här klassen är en tabell i databasen
@Table(name = "mekaniker")    // ... och tabellen heter mekaniker
public class Mekaniker {

    @Id                                                 // Primärnyckel
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Databasen räknar upp id själv (AUTO_INCREMENT)
    @Column(name = "mekaniker_id")                      // Fältet heter id, men kolumnen heter mekaniker_id
    private Integer id;

    @Column(name = "namn", nullable = false)            // Namnet måste finnas (NOT NULL)
    private String namn;

    private String telefon;                             // Ingen @Column behövs: kolumnen heter också telefon

    // En mekaniker har många verkstadstider.
    // mappedBy = "mekaniker" betyder: kopplingen ägs av fältet "mekaniker" i Verkstadstid,
    // alltså kolumnen mekaniker_id i tabellen verkstadstid. Den här listan är bara den andra änden.
    @OneToMany(mappedBy = "mekaniker")
    private List<Verkstadstid> tider = new ArrayList<>();

    // Tom konstruktor: krävs av Hibernate, som skapar objektet först och fyller i fälten sedan
    public Mekaniker() {
    }

    // Konstruktor för en ny mekaniker. Inget id, det får den av databasen när den sparas.
    public Mekaniker(String namn, String telefon) {
        this.namn = namn;
        this.telefon = telefon;
    }

    // Getters. Ingen setId, eftersom id bara ska sättas av databasen.
    public Integer getId() {
        return id;
    }

    public List<Verkstadstid> getTider() {
        return tider;
    }

    public String getNamn() {
        return namn;
    }

    public String getTelefon() {
        return telefon;
    }

    // Hur en mekaniker ser ut när den skrivs ut. tider är inte med, då skulle utskriften bli lång.
    @Override
    public String toString() {
        return "Mekaniker{" +
                "id=" + id +
                ", namn='" + namn + '\'' +
                ", telefon='" + telefon + '\'' +
                '}';
    }
}
```

### `src/main/java/se/bilverkstad/model/Verkstadstid.java`

```java
package se.bilverkstad.model;

import jakarta.persistence.*; // JPA-annoteringarna (@Entity, @Id, @Column ...)
import java.time.LocalTime;    // Klockslag utan datum, passar kolumnen starttid (TIME)

// En bokningsbar tid på verkstaden, t.ex. "Däckbyte, måndag 13:00". Motsvarar WorkoutClass i gymuppgiften.
@Entity                         // Hibernate: den här klassen är en tabell i databasen
@Table(name = "verkstadstid")   // ... och tabellen heter verkstadstid
public class Verkstadstid {

    @Id                                                 // Primärnyckel
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Databasen räknar upp id själv (AUTO_INCREMENT)
    @Column(name = "tid_id")                            // Fältet heter id, men kolumnen heter tid_id
    private Integer id;

    @Column(nullable = false)       // Namnet på tjänsten, t.ex. "Däckbyte". Måste finnas.
    private String namn;

    @Column(nullable = false)       // Veckodag med versaler utan åäö, t.ex. "MANDAG"
    private String veckodag;

    @Column(nullable = false)       // När tiden börjar, t.ex. 13:00
    private LocalTime starttid;

    @Column(name = "max_bilar", nullable = false) // Hur många bilar som får plats. Databasen kräver > 0 (CHECK).
    private Integer maxBilar;

    @ManyToOne(optional = false) //betyder att många verkstadstider kan höra till samma mekaniker.
    @JoinColumn(name="mekaniker_id") //är främmande nyckeln i tabellen verkstadstid.
    private Mekaniker mekaniker;

    // Tom konstruktor: krävs av Hibernate, som skapar objektet först och fyller i fälten sedan
    public Verkstadstid() {
    }

    // Konstruktor för en ny tid. Inget id, det får den av databasen när den sparas.
    public Verkstadstid(String namn, String veckodag, LocalTime starttid, Integer maxBilar, Mekaniker mekaniker) {
        this.namn = namn;
        this.veckodag = veckodag;
        this.starttid = starttid;
        this.maxBilar = maxBilar;
        this.mekaniker = mekaniker;
    }

    // Getters: läser fälten
    public Integer getId() {
        return id;
    }

    public String getNamn() {
        return namn;
    }

    public String getVeckodag() {
        return veckodag;
    }

    public LocalTime getStarttid() {
        return starttid;
    }

    public Integer getMaxBilar() {
        return maxBilar;
    }

    public Mekaniker getMekaniker() {
        return mekaniker;
    }

    // Setters: ändrar fälten. Ingen setId, eftersom id bara ska sättas av databasen.
    // En ändring sparas inte förrän objektet skickas till repositoryts update.
    public void setNamn(String namn) {
        this.namn = namn;
    }

    public void setVeckodag(String veckodag) {
        this.veckodag = veckodag;
    }

    public void setStarttid(LocalTime starttid) {
        this.starttid = starttid;
    }

    public void setMaxBilar(Integer maxBilar) {
        this.maxBilar = maxBilar;
    }

    public void setMekaniker(Mekaniker mekaniker) {
        this.mekaniker = mekaniker;
    }

    // Hur en tid ser ut när den skrivs ut, t.ex. i Main
    @Override
    public String toString() {
        return "Verkstadstid{" +
                "id=" + id +
                ", namn='" + namn + '\'' +
                ", veckodag='" + veckodag + '\'' +
                ", starttid=" + starttid +
                ", maxBilar=" + maxBilar +
                '}';
    }
}
```

### `src/main/java/se/bilverkstad/model/Agare.java`

Ägaren motsvarar Member i gymuppgiften (VG). `@ManyToMany` med `@JoinTable` beskriver kopplingstabellen `bokning`. Fältet är ett `Set`, så att samma tid inte kan finnas två gånger och kopplingstabellen får kompositnyckeln `(agare_id, tid_id)`.

```java
package se.bilverkstad.model;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "agare")
public class Agare {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "agare_id")
    private Integer id;

    @Column(name = "namn",nullable = false)
    private String namn;

    @Column(name = "telefon")
    private String telefon;

    @Column(name = "mejl", unique = true)
    private String mejl;

    // En ägare kan boka många tider, och en tid kan ha många ägare.
    // Agare äger kopplingen, som sparas i kopplingstabellen bokning.
    @ManyToMany
    @JoinTable(
            name = "bokning",                                  // Kopplingstabellens namn
            joinColumns = @JoinColumn(name = "agare_id"),      // Kolumnen som pekar på den här klassen (Agare)
            inverseJoinColumns = @JoinColumn(name = "tid_id")  // Kolumnen som pekar på andra sidan (Verkstadstid)
    )
    private Set<Verkstadstid> tider = new HashSet<>(); //Inga dubletter. Bättre med JPA Buddy och Hibernate till skillnad från en lista.

    public Agare() {
    }

    public Agare(String namn, String telefon, String mejl) {
        this.namn = namn;
        this.telefon = telefon;
        this.mejl = mejl;
    }

    public Integer getId() {
        return id;
    }

    public String getNamn() {
        return namn;
    }

    public String getTelefon() {
        return telefon;
    }

    public String getMejl() {
        return mejl;
    }

    public Set<Verkstadstid> getTider() {
        return tider;
    }

    @Override
    public String toString() {
        return "Agare{" +
                "id=" + id +
                ", namn='" + namn + '\'' +
                ", telefon='" + telefon + '\'' +
                ", mejl='" + mejl + '\'' +
                '}';
    }
}
```

### `src/main/java/se/bilverkstad/repository/VerkstadstidRepository.java`

Läsande metoder (`findById`, `findAll`, `findByVeckodag`) körs utan transaktion. Skrivande metoder (`create`, `update`, `delete`) körs i en transaktion med `commit`, och med `rollback` om något går fel. Varje metod öppnar en egen `EntityManager` och stänger den i `finally`, så den stängs alltid. `findByVeckodag` använder JPQL med den namngivna parametern `:veckodag`, ingen strängsammanfogning.

```java
package se.bilverkstad.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import se.bilverkstad.model.Verkstadstid;

import java.util.List;

// All kontakt med tabellen verkstadstid går genom den här klassen (CRUD = Create, Read, Update, Delete).
// Motsvarar WorkoutClassRepository i gymuppgiften.
//
// Mönstret i varje metod:
//  - Öppna en egen EntityManager (em). Det är "samtalet" med databasen.
//  - Läsande metoder behöver ingen transaktion.
//  - Skrivande metoder körs i en transaktion: begin -> ändra -> commit.
//    Går något fel görs rollback, så att inget halvfärdigt sparas.
//  - em stängs alltid i finally, även om något gick fel.
public class VerkstadstidRepository {

    // Fabriken som skapar EntityManagers. Skapas en gång i Main och delas här.
    private final EntityManagerFactory emf;

    public VerkstadstidRepository(EntityManagerFactory emf) { //Konstruktor
        this.emf = emf;
    }

    // CREATE: sparar en ny tid (INSERT). Efteråt har objektet fått sitt id från databasen.
    public void create(Verkstadstid tid) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();   // Starta transaktionen
            em.persist(tid);               // Lägg till den nya tiden
            em.getTransaction().commit();  // Spara på riktigt
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback(); // Något gick fel: ångra allt i transaktionen
            }
            throw e;                       // Skicka felet vidare, så att den som anropade ser det
        } finally {
            em.close();                    // Stängs alltid, oavsett hur det gick
        }
    }

    // READ: hämtar en tid via id (primärnyckeln). Ger null om den inte finns.
    public Verkstadstid findById(Integer id) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.find(Verkstadstid.class, id);
        } finally {
            em.close(); // Körs även efter return
        }
    }

    // READ: hämtar alla tider.
    // JPQL ser ut som SQL men frågar mot klassen Verkstadstid, inte tabellen. v är ett alias.
    public List<Verkstadstid> findAll() { //Hitta alla verkstadstider
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT v FROM Verkstadstid v", Verkstadstid.class).getResultList();
        } finally {
            em.close();
        }
    }

    // UPDATE: sparar ändringar i en tid som redan finns (UPDATE).
    // merge kopierar värdena till ett objekt som Hibernate hanterar och returnerar den kopian.
    public Verkstadstid update(Verkstadstid tid) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Verkstadstid uppdaterad = em.merge(tid); //Lagrar den uppdaterade tiden
            em.getTransaction().commit();
            return uppdaterad; //Returnerar den uppdaterade tiden
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback(); // Något gick fel: ångra allt i transaktionen
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // DELETE: tar bort en tid via id (DELETE).
    public void delete(Integer id) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Verkstadstid tid = em.find(Verkstadstid.class, id); //Hämtas i samma em, annars går den inte att ta bort
            if (tid != null) { //Finns inget med det id:t händer ingenting
                em.remove(tid);
            }
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback(); // Något gick fel: ångra allt i transaktionen
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // READ: hämtar alla tider en viss veckodag, t.ex. "MANDAG".
    // :veckodag är en namngiven parameter (platshållare). setParameter fyller i värdet.
    // Värdet klistras aldrig in i strängen, så ingen kan smyga in egen SQL (SQL-injektion).
    public List<Verkstadstid> findByVeckodag(String veckodag) { //Här har vi en lista att lagra tider då man kan ha flera tider på samma veckodag
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT v FROM Verkstadstid v WHERE v.veckodag = :veckodag", Verkstadstid.class)
                    .setParameter("veckodag", veckodag)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
```

### `src/main/java/se/bilverkstad/repository/AgareRepository.java`

Ägare och bokningar (VG). `boka` hämtar ägaren och tiden i samma `EntityManager` och lägger tiden i ägarens `tider`; vid `commit` skriver Hibernate själv raden i `bokning`. `findTiderForAgare` visar en ägares tider med JPQL (`JOIN a.tider`) och den namngivna parametern `:agareId`.

```java
package se.bilverkstad.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import se.bilverkstad.model.Agare;
import se.bilverkstad.model.Verkstadstid;

import java.util.List;

// Ägare och deras bokningar (VG). Motsvarar Member i gymuppgiften.
// Samma mönster som VerkstadstidRepository: egen EntityManager per metod, transaktion bara när något ändras,
// och em stängs alltid i finally.
public class AgareRepository {

    // Fabriken som skapar EntityManagers. Skapas en gång i Main och delas här.
    private final EntityManagerFactory emf;

    public AgareRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    // READ: hämtar alla ägare
    public List<Agare> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT a FROM Agare a", Agare.class).getResultList();
        } finally {
            em.close();
        }
    }

    // Bokar en ägare på en verkstadstid (en ny rad i tabellen bokning)
    // Båda hämtas i samma em, så Hibernate bevakar dem. Vid commit ser Hibernate att ägarens tider
    // har ändrats och skriver själv INSERT INTO bokning (agare_id, tid_id). Ingen persist eller SQL behövs.
    public void boka(Integer agareId, Integer tidId) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Agare agare = em.find(Agare.class, agareId);
            Verkstadstid tid = em.find(Verkstadstid.class, tidId);
            agare.getTider().add(tid); // Kopplingen läggs till. Set gör att samma tid inte kan bokas två gånger.
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback(); // Något gick fel: ångra allt i transaktionen
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // READ: hämtar alla tider som en ägare har bokat.
    // JOIN a.tider går via @ManyToMany, så Hibernate använder tabellen bokning själv.
    // En JPQL-fråga i stället för agare.getTider(): tiderna hämtas lat (LAZY) och skulle laddas först
    // efter att em stängts, vilket ger LazyInitializationException.
    public List<Verkstadstid> findTiderForAgare(Integer agareId) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT v FROM Agare a JOIN a.tider v WHERE a.id = :agareId", Verkstadstid.class)
                    .setParameter("agareId", agareId)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
```

### `src/main/java/se/bilverkstad/Main.java`

Visar alla CRUD-operationer med utskrifter. `Main` skapar en egen testtid, ändrar den och tar sedan bort den. VG-delen läser alla ägare med deras bokningar, bokar Erik på en tid och visar hans tider.

```java
package se.bilverkstad;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import se.bilverkstad.model.Agare;
import se.bilverkstad.model.Mekaniker;
import se.bilverkstad.model.Verkstadstid;
import se.bilverkstad.repository.AgareRepository;
import se.bilverkstad.repository.VerkstadstidRepository;

import java.time.LocalTime;

// Startar programmet och visar alla CRUD-operationer i VerkstadstidRepository med utskrifter.
// Main skapar en egen testtid, ändrar den och tar bort den igen, så databasen ser likadan ut efter varje körning.
public class Main {
    static void main() { // Kortare main utan String[] args, fungerar sedan Java 25
        // Fabriken läser persistence.xml (persistence-unit "bilverkstad") och startar HikariCP-poolen.
        // Den skapas en gång för hela programmet.
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("bilverkstad");
        try {
            VerkstadstidRepository repo = new VerkstadstidRepository(emf);
            IO.println("Startar");

            // READ: Skriv ut alla tider
            IO.println("\n--- Alla verkstadstider (findAll) ---");
            for (Verkstadstid tid : repo.findAll()) {
                IO.println(tid);
            }

            // READ: Skriv ut en tid via id
            IO.println("\n--- Verkstadstid med id 1 (findById) ---");
            IO.println(repo.findById(1));

            // CREATE: Skapa en ny tid. Mekanikern lånas från tid 1, eftersom mekaniker_id är NOT NULL
            IO.println("\n--- Skapa ny verkstadstid (create) ---");
            Mekaniker mek = repo.findById(1).getMekaniker();
            Verkstadstid ny = new Verkstadstid("Vinterkontroll", "FREDAG", LocalTime.of(14, 0), 3, mek);
            repo.create(ny);
            IO.println(ny); // Har nu fått sitt id från databasen

            // UPDATE: Ändra maxbilar och spara
            IO.println("\n--- Uppdatera verkstadstiden(update) ---");
            ny.setMaxBilar(5);           // Ändrar bara Java-objektet ...
            IO.println(repo.update(ny)); // ... update sparar ändringen i databasen

            // READ: Alla tider på fredag (JPQL med namngiven parameter)
            IO.println("\n--- Tider på FREDAG (findByVeckodag) ---");
            for (Verkstadstid tid : repo.findByVeckodag("FREDAG")) {
                IO.println(tid);
            }

            // DELETE: Ta bort testtiden, så att Main lämnar databasen som den var
            IO.println("\n--- Ta bort verkstadstiden (delete) ---");
            repo.delete(ny.getId());
            IO.println("Efter delete, findById(" + ny.getId() + "): " + repo.findById(ny.getId())); // null = borta


            AgareRepository agareRepo = new AgareRepository(emf);
            // READ (VG): Skriver ut alla ägare och deras bokade tider
            IO.println("\n--- Skriv ut alla ägare och deras bokningar");
            for (Agare agare : agareRepo.findAll()) {
                IO.println(agare);
                for (Verkstadstid tid : agareRepo.findTiderForAgare(agare.getId())) {
                    IO.println("  " + tid);
                }
            }
            // BOKA (VG): Erik bokar Besiktningskontroll
            IO.println("\n--- BOKA (VG): Erik bokar Besiktningskontroll");
            agareRepo.boka(2, 14);
            IO.println("\n--- BOKA (VG): Erik bokar Besiktningskontroll (koll)");
            for (Verkstadstid tid : agareRepo.findTiderForAgare(2)) {
                IO.println("  " + tid);
            }
        } finally {
            emf.close(); // Stänger fabriken och HikariCP-poolen, även om något gick fel
        }
    }
}
```

<details>
<summary>Övriga entiteter: Bilmodell, Servicetyp</summary>

### `src/main/java/se/bilverkstad/model/Bilmodell.java`

```java
package se.bilverkstad.model;

import jakarta.persistence.*; //Används för Jakarta Persistence = JPA (Java Persistence API)

// En bilmodell, t.ex. "Volvo XC60 T8 LADDHYBRID". Från verkstadens tidigare tabeller.
@Entity //talar om för Hibernate att klassen motsvarar en tabell i databasen
//Tabellnamn i databasen. Samma märke + modell + motor får bara finnas en gång (UNIQUE).
@Table(name = "bilmodell", uniqueConstraints = @UniqueConstraint(columnNames = {"marke", "modell", "motorbeteckning"}))
public class Bilmodell {

    @Id // Primärnyckel
    @GeneratedValue(strategy = GenerationType.IDENTITY) //Databasen genererar ett unikt ID för varje ny rad
    @Column(name = "modell_id") //fältet heter id men kolumnen heter modell_id
    private Integer id;

    @Column(name = "marke", nullable = false, length = 50)  // T.ex. "Volvo". Högst 50 tecken.
    private String marke;
    @Column(name = "modell", nullable = false, length = 50) // T.ex. "XC60"
    private String modell;

    @Column(name = "motorbeteckning", nullable = false, length = 30) // T.ex. "T8"
    private String motorbeteckning;

    @Column(name = "drivmedel", nullable = false, length = 12) // BENSIN, DIESEL, HYBRID, LADDHYBRID eller EL
    private String drivmedel;


    // Tom konstruktor för Hibernate. protected = bara Hibernate (och paketet) ska använda den.
    protected Bilmodell() {
    }

    // Konstruktor för en ny bilmodell. Inget id, det sätter databasen.
    public Bilmodell(String marke, String modell, String motorbeteckning, String drivmedel) {
        this.marke = marke;
        this.modell = modell;
        this.motorbeteckning = motorbeteckning;
        this.drivmedel = drivmedel;
    }

    // Getters och setters. Ingen setId, eftersom id bara ska sättas av databasen.
    public String getMarke() {
        return marke;
    }

    public String getModell() {
        return modell;
    }

    public void setMarke(String marke) {
        this.marke = marke;
    }

    public void setModell(String modell) {
        this.modell = modell;
    }

    public Integer getId() {
        return id;
    }

    public String getMotorbeteckning() {
        return motorbeteckning;
    }

    public String getDrivmedel() {
        return drivmedel;
    }

    public void setMotorbeteckning(String motorbeteckning) {
        this.motorbeteckning = motorbeteckning;
    }

    public void setDrivmedel(String drivmedel) {
        this.drivmedel = drivmedel;
    }

    // Utskrift som en rad text, t.ex. "Volvo XC60 T8 LADDHYBRID"
    @Override
    public String toString() {
        return marke + " " + modell + " " + motorbeteckning + " " + drivmedel;
    }
}
```

### `src/main/java/se/bilverkstad/model/Servicetyp.java`

```java
package se.bilverkstad.model;
import jakarta.persistence.*;
import java.math.BigDecimal; //Behövs för priset. BigDecimal räknar exakt med pengar, till skillnad från double.

// En sorts service som verkstaden erbjuder, t.ex. "Basservice". Från verkstadens tidigare tabeller.
@Entity                      // Hibernate: den här klassen är en tabell i databasen
@Table(name = "servicetyp")  // ... och tabellen heter servicetyp
public class Servicetyp {
    @Id //Primärnyckel
    @GeneratedValue(strategy = GenerationType.IDENTITY) //DB räknar upp värdet själv
    @Column(name = "servicetyp_id") //Eftersom kolumnen heter servicetyp_id och inte id
    private Integer id;

    @Column(name = "namn", nullable = false, unique = true,length = 50) // Måste finnas och får inte förekomma två gånger
    private String namn;

    @Column(name="innehall", length=500) // Vad servicen innehåller. Får vara tom.
    private String innehall;

    @Column(name="pris", nullable = false, precision=10, scale=2) // Högst 10 siffror, varav 2 decimaler (DECIMAL(10,2))
    private BigDecimal pris;

    // Tom konstruktor för Hibernate. protected = bara Hibernate (och paketet) ska använda den.
    protected Servicetyp() {
    }

    // Konstruktor för en ny servicetyp. Inget id, det sätter databasen.
    public Servicetyp(String namn, String innehall, BigDecimal pris) {
        this.namn = namn;
        this.innehall = innehall;
        this.pris = pris;
    }

    // Getters och setters. Ingen setId, eftersom id bara ska sättas av databasen.
    public String getNamn() {
        return namn;
    }

    public String getInnehall() {
        return innehall;
    }

    public BigDecimal getPris() {
        return pris;
    }

    public void setNamn(String namn) {
        this.namn = namn;
    }

    public void setInnehall(String innehall) {
        this.innehall = innehall;
    }

    public void setPris(BigDecimal pris) {
        this.pris = pris;
    }

    public Integer getId() {
        return id;
    }

    // Hur en servicetyp ser ut när den skrivs ut
    @Override
    public String toString() {
        return "Servicetyp{" +
                "namn='" + namn + '\'' +
                ", pris=" + pris +
                '}';
    }
}
```

</details>

## Programförlopp

Så här ser en körning av `Main` ut, steg för steg. Raderna som börjar med `Hibernate:` är SQL:en som Hibernate skickar till MySQL (den visas eftersom `hibernate.show_sql` är `true` i `persistence.xml`). Kolumnlistorna är förkortade till `...`.

### 0. Start

`Persistence.createEntityManagerFactory("bilverkstad")` läser `persistence.xml`, hämtar användare och lösenord ur `hibernate.properties` och startar HikariCP-poolen (högst 5 anslutningar). Sedan skapas `repo`.

```
Startar
```

### 1. `findAll`: alla tider

```
Hibernate: select ... from verkstadstid v1_0
Hibernate: select ... from mekaniker m1_0 where m1_0.mekaniker_id=?
Hibernate: select ... from mekaniker m1_0 where m1_0.mekaniker_id=?
Verkstadstid{id=1, namn='Däckbyte', veckodag='MANDAG', starttid=13:00, maxBilar=6}
Verkstadstid{id=2, namn='Oljebyte', veckodag='MANDAG', starttid=08:00, maxBilar=4}
...
Verkstadstid{id=14, namn='Besiktningskontroll', veckodag='LORDAG', starttid=10:00, maxBilar=4}
```

JPQL-frågan `SELECT v FROM Verkstadstid v` blir en vanlig `select`. `@ManyToOne` hämtar mekanikern direkt som standard, därför två extra frågor: en per mekaniker som har tider. Lisa Nord har inga tider och hämtas inte.

### 2. `findById(1)`: en tid via id

```
Hibernate: select ... from verkstadstid v1_0 join mekaniker m1_0 on m1_0.mekaniker_id=v1_0.mekaniker_id where v1_0.tid_id=?
Verkstadstid{id=1, namn='Däckbyte', veckodag='MANDAG', starttid=13:00, maxBilar=6}
```

`em.find` slår upp primärnyckeln och tar med mekanikern i samma fråga med en `join`.

### 3. `create`: ny tid

```
Hibernate: select ... where v1_0.tid_id=?
Hibernate: insert into verkstadstid (max_bilar,mekaniker_id,namn,starttid,veckodag) values (?,?,?,?,?)
Verkstadstid{id=15, namn='Vinterkontroll', veckodag='FREDAG', starttid=14:00, maxBilar=3}
```

Först lånas mekanikern från tid 1 (`findById(1)`). `persist` blir en `insert`, databasen ger raden id 15 (AUTO_INCREMENT) och Hibernate skriver tillbaka det i objektet. `?` är parametrar: värdena klistras aldrig in i SQL-strängen.

### 4. `update`: maxBilar 3 → 5

```
Hibernate: select ... where v1_0.tid_id=?
Hibernate: update verkstadstid set max_bilar=?,mekaniker_id=?,namn=?,starttid=?,veckodag=? where tid_id=?
Verkstadstid{id=15, namn='Vinterkontroll', veckodag='FREDAG', starttid=14:00, maxBilar=5}
```

`setMaxBilar(5)` ändrar bara Java-objektet. `merge` läser raden, jämför och kör `update`. Ändringen sparas vid `commit`.

### 5. `findByVeckodag("FREDAG")`: sök på veckodag

```
Hibernate: select ... from verkstadstid v1_0 where v1_0.veckodag=?
Verkstadstid{id=4, namn='Bromskontroll', veckodag='FREDAG', starttid=10:30, maxBilar=2}
Verkstadstid{id=13, namn='Däckbyte', veckodag='FREDAG', starttid=08:00, maxBilar=6}
Verkstadstid{id=15, namn='Vinterkontroll', veckodag='FREDAG', starttid=14:00, maxBilar=5}
```

Den namngivna parametern `:veckodag` blir `?` i SQL:en. Den nya tiden syns med `maxBilar=5`, alltså har både create och update sparats i databasen.

### 6. `delete`: ta bort tiden igen

```
Hibernate: select ... where v1_0.tid_id=?
Hibernate: delete from verkstadstid where tid_id=?
Hibernate: select ... where v1_0.tid_id=?
Efter delete, findById(15): null
```

Tiden hämtas först i samma `EntityManager` (`remove` fungerar bara på objekt som den hanterar), sedan körs `delete`. Kontrollen med `findById` ger `null`: raden är borta.

### 7. VG: ägare och deras bokningar (`AgareRepository.findAll` + `findTiderForAgare`)

```
--- Skriv ut alla ägare och deras bokningar
Hibernate: select ... from agare a1_0
Agare{id=1, namn='Anna Svensson', telefon='070-123 45 67', mejl='anna@exempel.se'}
Hibernate: select ... from agare a1_0 join bokning t1_0 on a1_0.agare_id=t1_0.agare_id join verkstadstid t1_1 on ... where a1_0.agare_id=?
  Verkstadstid{id=1, namn='Däckbyte', veckodag='MANDAG', starttid=13:00, maxBilar=6}
  Verkstadstid{id=2, namn='Oljebyte', veckodag='MANDAG', starttid=08:00, maxBilar=4}
Agare{id=2, namn='Erik Holm', telefon='073-987 65 43', mejl='erik@exempel.se'}
  Verkstadstid{id=1, namn='Däckbyte', veckodag='MANDAG', starttid=13:00, maxBilar=6}
  Verkstadstid{id=4, namn='Bromskontroll', veckodag='FREDAG', starttid=10:30, maxBilar=2}
Agare{id=3, namn='Sofia Lindqvist', telefon='076-555 12 34', mejl='sofia@exempel.se'}
  Verkstadstid{id=1, namn='Däckbyte', veckodag='MANDAG', starttid=13:00, maxBilar=6}
  Verkstadstid{id=3, namn='Basservice', veckodag='ONSDAG', starttid=09:00, maxBilar=3}
  Verkstadstid{id=8, namn='Elbilsservice', veckodag='TISDAG', starttid=10:00, maxBilar=2}
```

Först hämtas alla ägare, sedan varje ägares tider. JPQL-frågan `SELECT v FROM Agare a JOIN a.tider v WHERE a.id = :agareId` blir två `join` i SQL:en: via kopplingstabellen `bokning` till `verkstadstid`. Tabellen `bokning` nämns aldrig i Java-koden, Hibernate vet om den från `@JoinTable`.

### 8. VG: Erik bokar Besiktningskontroll (`boka`)

```
--- BOKA (VG): Erik bokar Besiktningskontroll
Hibernate: select ... from agare a1_0 where a1_0.agare_id=?
Hibernate: select ... from verkstadstid v1_0 join mekaniker m1_0 ... where v1_0.tid_id=?
Hibernate: select ... from bokning t1_0 join verkstadstid t1_1 ... where t1_0.agare_id=?
Hibernate: insert into bokning (agare_id,tid_id) values (?,?)

--- BOKA (VG): Erik bokar Besiktningskontroll (koll)
  Verkstadstid{id=1, namn='Däckbyte', veckodag='MANDAG', starttid=13:00, maxBilar=6}
  Verkstadstid{id=4, namn='Bromskontroll', veckodag='FREDAG', starttid=10:30, maxBilar=2}
  Verkstadstid{id=14, namn='Besiktningskontroll', veckodag='LORDAG', starttid=10:00, maxBilar=4}
```

`boka(2, 14)` hämtar ägaren och tiden med `em.find` i samma `EntityManager`, och ägarens `tider` laddas när tiden läggs till. Vid `commit` ser Hibernate att setet har en ny tid och skriver själv `insert into bokning`. Eriks tider är nu tre.

Bokningen ligger kvar i databasen. Vid nästa körning finns Besiktningskontroll redan med i steg 7, och `boka` gör ingenting: tiden finns redan i `Set`:et, så ingen `insert` körs (kompositnyckeln hade också stoppat en dubblett). Kör `create.sql` för att börja om från testdatan.

### 9. Slut

`finally` kör `emf.close()`, som stänger fabriken och anslutningspoolen. Tabellen `verkstadstid` har 14 tider igen, precis som före körningen.

## Projektets filer

```
bilverkstad/
├── pom.xml                              Maven: Hibernate 7, HikariCP, MySQL-drivrutin
├── docker-compose.yml                   startar MySQL (lösenorden läses från .env)
├── .env.example                         mall för .env
├── sql/create.sql                       skapar databasen, tabellerna och testdatan
└── src/main/
    ├── resources/
    │   ├── hibernate.properties.example mall för appens användare och lösenord
    │   └── META-INF/persistence.xml     anslutning, pool och lista över entiteterna
    └── java/se/bilverkstad/
        ├── Main.java                    kör alla CRUD-operationer med utskrifter
        ├── repository/
        │   ├── VerkstadstidRepository.java  create, findById, findAll, update, delete, findByVeckodag
        │   └── AgareRepository.java         findAll, boka, findTiderForAgare (VG)
        └── model/                       en entitetsklass per tabell
            ├── Agare.java               @ManyToMany + @JoinTable(name = "bokning")
            ├── Mekaniker.java           @OneToMany(mappedBy = "mekaniker")
            ├── Verkstadstid.java        @ManyToOne till Mekaniker
            ├── Bilmodell.java
            └── Servicetyp.java
```

## Arbetsmetod: entiteten först, sedan SQL med JPA Buddy

Nya tabeller (från VG-delen: `agare` och kopplingstabellen `bokning`) tas fram i den här ordningen:

1. **Entiteten först.** Jag skriver Java-klassen med JPA-annoteringarna, t.ex. `@Column(nullable = false)` för NOT NULL, `@Column(unique = true)` för UNIQUE och `@ManyToMany` med `@JoinTable` för kopplingstabellen.
2. **SQL:en genereras med JPA Buddy.** I IntelliJ används JPA Buddys **Generate DDL by Entities** med MySQL som databas. JPA Buddy skriver `CREATE TABLE` utifrån annoteringarna.
3. **Granskning.** Den genererade SQL:en jämförs med uppgiften innan den läggs in i `sql/create.sql`: kolumntyper, NOT NULL, UNIQUE, främmande nycklar och kompositnyckeln. CHECK-villkor (som `max_bilar > 0`) skrivs för hand om JPA Buddy inte tar med dem.
4. **Testdatan** (`INSERT`) skrivs för hand, eftersom JPA Buddy bara genererar tabellerna.

Fördelen är att Java-klassen och tabellen alltid beskriver samma sak: SQL:en kommer från entiteten i stället för att skrivas två gånger.

## AI-verktyg

Jag har använt **Claude Code** som handledare under arbetet. Så här fördelades arbetet:

| Del | Vem |
|---|---|
| Hur verkstaden motsvarar gymfallet, och i vilken ordning delarna byggs | Förslag från Claude, valt av mig |
| SQL-frågorna (fråga 1–4) | JPA Buddy |
| Testdatan i `create.sql` | Vald av mig, med hjälp av Claude |
| `persistence.xml`, `pom.xml` och den här README:n | Med hjälp av Claude |
| Java-koden | Skriven av mig, steg för steg. Claude granskade varje steg. |
| Getters, setters, konstruktorer och `toString()` | Genererade med IntelliJ (**Alt+Insert → Generate**) |
