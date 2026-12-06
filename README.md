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

Databasen innehåller också verkstadens tidigare tabeller (ägare, bilar, bilmodeller, service och reservdelar).

## Teknik

| | |
|---|---|
| Språk | Java 27 |
| Databas | MySQL i Docker |
| ORM | Jakarta Persistence (JPA) med Hibernate 7.4 |
| Anslutningspool | HikariCP (via `hibernate-hikaricp`) |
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
    SERVICEBESOK ||--o{ ANVAND_DEL : "använde"
    RESERVDEL ||--o{ ANVAND_DEL : "används i"
    RESERVDEL ||--o{ INKOP : "beställs i"
```

- Märke, modell, motor och drivmedel ligger i `bilmodell`, inte i `bil`, eftersom de följer av modellvarianten och inte av regnumret (3NF).
- Varje använd reservdel är en egen rad i `anvand_del` (1NF).
- Priset kopieras till besöket och delraden, så gamla kvitton ändras inte när priserna höjs.

</details>

## SQL-kod: `sql/create.sql`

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
                            FOREIGN KEY(mekaniker_id) REFERENCES mekaniker(mekaniker_id)
);
CREATE TABLE agare (
                       agare_id INT AUTO_INCREMENT PRIMARY KEY,
                       namn     VARCHAR(100) NOT NULL,
                       telefon  VARCHAR(20),
                       mejl     VARCHAR(100) UNIQUE
);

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

CREATE TABLE reservdel (
                           artikelnr         VARCHAR(20) PRIMARY KEY,
                           namn              VARCHAR(100) NOT NULL,
                           pris              DECIMAL(10,2) NOT NULL CHECK (pris >= 0),
                           lagersaldo        INT NOT NULL CHECK (lagersaldo >= 0),
                           bestallningsgrans INT NOT NULL,
                           bestallningsantal INT NOT NULL CHECK (bestallningsantal > 0)
);

CREATE TABLE anvand_del (
                            rad_id    INT AUTO_INCREMENT PRIMARY KEY,
                            besok_id  INT NOT NULL,
                            artikelnr VARCHAR(20) NOT NULL,
                            antal     INT NOT NULL CHECK (antal > 0),
                            styckpris DECIMAL(10,2) NOT NULL CHECK (styckpris >= 0),
                            UNIQUE (besok_id, artikelnr),
                            FOREIGN KEY (besok_id)  REFERENCES servicebesok(besok_id) ON DELETE CASCADE,
                            FOREIGN KEY (artikelnr) REFERENCES reservdel(artikelnr)
);

CREATE TABLE inkop (
                       inkop_id  INT AUTO_INCREMENT PRIMARY KEY,
                       artikelnr VARCHAR(20) NOT NULL,
                       antal     INT NOT NULL CHECK (antal > 0),
                       datum     DATE NOT NULL,
                       status    VARCHAR(10) NOT NULL DEFAULT 'BESTALLD',
                       FOREIGN KEY (artikelnr) REFERENCES reservdel(artikelnr)
);

-- Testdata för de gamla tabellerna (från META-INF/testdata.sql)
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

INSERT INTO reservdel (artikelnr, namn, pris, lagersaldo, bestallningsgrans, bestallningsantal)
VALUES ('OF-123', 'Oljefilter', 189, 4, 3, 20);
INSERT INTO reservdel (artikelnr, namn, pris, lagersaldo, bestallningsgrans, bestallningsantal)
VALUES ('LF-200', 'Luftfilter', 249, 10, 3, 15);
INSERT INTO reservdel (artikelnr, namn, pris, lagersaldo, bestallningsgrans, bestallningsantal)
VALUES ('OLJA-5W30', 'Motorolja 5W-30, 1 liter', 119, 40, 10, 60);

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


-- Mekaniker. Lisa (id 3) har inga verkstadstider.
INSERT INTO mekaniker (namn, telefon) VALUES ('Johan Berg', '070-111 22 33');
INSERT INTO mekaniker (namn, telefon) VALUES ('Maria Ek', '072-444 55 66');
INSERT INTO mekaniker (namn, telefon) VALUES ('Lisa Nord', '076-777 88 99');

-- Verkstadstider. Två på måndag, så sorteringen på starttid syns.
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, mekaniker_id) VALUES ('Däckbyte', 'MANDAG', '13:00:00', 6, 1);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, mekaniker_id) VALUES ('Oljebyte', 'MANDAG', '08:00:00', 4, 2);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, mekaniker_id) VALUES ('Basservice', 'ONSDAG', '09:00:00', 3, 1);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, mekaniker_id) VALUES ('Bromskontroll', 'FREDAG', '10:30:00', 2, 2);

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
| Johan Berg | 2 |
| Maria Ek | 2 |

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

## Java-kod

Konfiguration och entiteter. Repositoryt och `Main` läggs till här när de är klara.

### `src/main/resources/META-INF/persistence.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<persistence xmlns="https://jakarta.ee/xml/ns/persistence"
             xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
             xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence https://jakarta.ee/xml/ns/persistence/persistence_3_0.xsd"
             version="3.0">

    <persistence-unit name="bilverkstad">
        <!-- Entitetsklasserna. Hibernate letar inte upp dem själv, så alla måste stå här. -->
        <class>se.bilverkstad.model.Mekaniker</class>
        <class>se.bilverkstad.model.Verkstadstid</class>
        <class>se.bilverkstad.model.Bilmodell</class>
        <class>se.bilverkstad.model.Servicetyp</class>
        <class>se.bilverkstad.model.Reservdel</class>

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

import jakarta.persistence.*;
import java.util.List;
import java.util.ArrayList;

@Entity
@Table(name = "mekaniker")
public class Mekaniker {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="mekaniker_id")
    private Integer id;

    @Column(name="namn", nullable = false)
    private String namn;

    private String telefon;

    @OneToMany(mappedBy = "mekaniker")
    private List<Verkstadstid> tider = new ArrayList<>();

    //Tom konstruktor + Konstruktor

    public Mekaniker() {
    }

    public Mekaniker(String namn, String telefon) {
        this.namn = namn;
        this.telefon = telefon;
    }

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

import jakarta.persistence.*;
import java.time.LocalTime;

@Entity
@Table(name = "verkstadstid")
public class Verkstadstid {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tid_id")
    private Integer id;

    @Column(nullable = false)
    private String namn;

    @Column(nullable = false)
    private String veckodag;

    @Column(nullable = false)
    private LocalTime starttid;

    @Column(name = "max_bilar", nullable = false)
    private Integer maxBilar;

    @ManyToOne(optional = false) //betyder att många verkstadstider kan höra till samma mekaniker.
    @JoinColumn(name="mekaniker_id") //är främmande nyckeln i tabellen verkstadstid.
    private Mekaniker mekaniker;

    public Verkstadstid() {
    }

    public Verkstadstid(String namn, String veckodag, LocalTime starttid, Integer maxBilar, Mekaniker mekaniker) {
        this.namn = namn;
        this.veckodag = veckodag;
        this.starttid = starttid;
        this.maxBilar = maxBilar;
        this.mekaniker = mekaniker;
    }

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

<details>
<summary>Övriga entiteter: Bilmodell, Servicetyp, Reservdel</summary>

### `src/main/java/se/bilverkstad/model/Bilmodell.java`

```java
package se.bilverkstad.model;

import jakarta.persistence.*; //Används för Jakarta Persistence = JPA (Java Persistence API)

@Entity //talar om för Hibernate att klassen motsvarar en tabell i databasen
//Tabellnamn i databasen
@Table(name = "bilmodell", uniqueConstraints = @UniqueConstraint(columnNames = {"marke", "modell", "motorbeteckning"}))
public class Bilmodell {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //Databasen genererar ett unikt ID för varje ny rad
    @Column(name = "modell_id") //fältet heter id men kolumnen heter modell_id
    private Integer id;

    @Column(name = "marke", nullable = false, length = 50)
    private String marke;
    @Column(name = "modell", nullable = false, length = 50)
    private String modell;

    @Column(name = "motorbeteckning", nullable = false, length = 30)
    private String motorbeteckning;

    @Column(name = "drivmedel", nullable = false, length = 12)
    private String drivmedel;


    protected Bilmodell() {
    }

    public Bilmodell(String marke, String modell, String motorbeteckning, String drivmedel) {
        this.marke = marke;
        this.modell = modell;
        this.motorbeteckning = motorbeteckning;
        this.drivmedel = drivmedel;
    }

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
import java.math.BigDecimal; //Behövs för priset

@Entity
@Table(name = "servicetyp")
public class Servicetyp {
    @Id //Primärnyckel
    @GeneratedValue(strategy = GenerationType.IDENTITY) //DB räknar upp värdet själv
    @Column(name = "servicetyp_id") //Eftersom kolumnen heter servicetyp_id och inte id
    private Integer id;

    @Column(name = "namn", nullable = false, unique = true,length = 50)
    private String namn;

    @Column(name="innehall", length=500)
    private String innehall;

    @Column(name="pris", nullable = false, precision=10, scale=2)
    private BigDecimal pris;

    protected Servicetyp() {
    }

    public Servicetyp(String namn, String innehall, BigDecimal pris) {
        this.namn = namn;
        this.innehall = innehall;
        this.pris = pris;
    }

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

    @Override
    public String toString() {
        return "Servicetyp{" +
                "namn='" + namn + '\'' +
                ", pris=" + pris +
                '}';
    }
}

```

### `src/main/java/se/bilverkstad/model/Reservdel.java`

```java
package se.bilverkstad.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "reservdel")
public class Reservdel {
    @Id
    @Column(name = "artikelnr", length = 20)
    private String artikelnr;

    @Column(name = "namn", nullable = false, length = 100)
    private String namn;

    @Column(name = "pris", nullable = false, precision = 10, scale = 2)
    private BigDecimal pris;

    @Column(name = "lagersaldo", nullable = false)
    private int lagersaldo;

    @Column(name = "bestallningsgrans", nullable = false)
    private int bestallningsgrans;

    @Column(name = "bestallningsantal", nullable = false)
    private int bestallningsantal;

    protected Reservdel() {
    }

    public Reservdel(String artikelnr, String namn, BigDecimal pris, int lagersaldo, int bestallningsgrans, int bestallningsantal) {
        this.artikelnr = artikelnr;
        this.namn = namn;
        this.pris = pris;
        this.lagersaldo = lagersaldo;
        this.bestallningsgrans = bestallningsgrans;
        this.bestallningsantal = bestallningsantal;
    }

    public String getNamn() {
        return namn;
    }

    public BigDecimal getPris() {
        return pris;
    }

    public int getLagersaldo() {
        return lagersaldo;
    }

    public int getBestallningsgrans() {
        return bestallningsgrans;
    }

    public int getBestallningsantal() {
        return bestallningsantal;
    }

    public void setNamn(String namn) {
        this.namn = namn;
    }

    public void setPris(BigDecimal pris) {
        this.pris = pris;
    }

    public void setLagersaldo(int lagersaldo) {
        this.lagersaldo = lagersaldo;
    }

    public void setBestallningsgrans(int bestallningsgrans) {
        this.bestallningsgrans = bestallningsgrans;
    }

    public void setBestallningsantal(int bestallningsantal) {
        this.bestallningsantal = bestallningsantal;
    }

    public String getArtikelnr() {
        return artikelnr;
    }

    public boolean behoverBestallas() {
        return lagersaldo <= bestallningsgrans;
    }

    @Override
    public String toString() {
        return "Reservdel{" +
                "artikelnr='" + artikelnr + '\'' +
                ", namn='" + namn + '\'' +
                ", pris=" + pris +
                ", lagersaldo=" + lagersaldo +
                '}';
    }
}

```

</details>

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
        └── model/                       en entitetsklass per tabell
            ├── Mekaniker.java           @OneToMany(mappedBy = "mekaniker")
            ├── Verkstadstid.java        @ManyToOne till Mekaniker
            ├── Bilmodell.java
            ├── Servicetyp.java
            └── Reservdel.java
```

## AI-verktyg

Jag har använt **Claude Code** som handledare under arbetet. Så här fördelades arbetet:

| Del | Vem |
|---|---|
| Hur verkstaden motsvarar gymfallet, och i vilken ordning delarna byggs | Förslag från Claude, valt av mig |
| SQL-frågorna (fråga 1–4) | Med hjälp av Claude |
| Testdatan i `create.sql` | Med hjälp av Claude |
| `persistence.xml`, `pom.xml` och den här README:n | Med hjälp av Claude |
| Java-koden | Skriven av mig, steg för steg. Claude granskade varje steg. |
| Getters, setters, konstruktorer och `toString()` | Genererade med IntelliJ (**Alt+Insert → Generate**) |
