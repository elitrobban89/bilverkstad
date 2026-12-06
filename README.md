# Bilverkstad

Ett system för en bilverkstad, byggt i Java med JPA. Det är inlämningsuppgift 3 i kursen *Utveckling mot databaser* och täcker LR6 (SQL), LR7 (databasmodell och normalisering) och LR8 (Java-app med CRUD via JPA).

Appen håller koll på bilarna som varit inne, vem som äger dem och vilken service som gjorts. När en service registreras sparas vilka reservdelar som gick åt och vad allt kostade. Lagret räknas ner automatiskt, och när en del når sin beställningsgräns beställer appen fler av sig själv.

## Teknik

| | |
|---|---|
| Språk | Java 27 |
| Databas | MySQL i Docker (testerna: H2 2.5 i minnet, MySQL-läge) |
| ORM | Jakarta Persistence (JPA) med Hibernate 7.4 |
| Bygg | Maven |
| Tester | JUnit 6 |

## Kom igång

**Starta MySQL**

```bash
docker compose up -d
```

Det startar MySQL på port 3306 med databasen `bilverkstad` och användaren `bilverkstad` (lösenord `bilverkstad`). Lösenorden gäller bara den lokala utvecklingsmiljön.

Har du redan en MySQL-container på port 3306 kan du använda den i stället. Stoppa den först om du hellre kör `docker compose`, annars krockar portarna. För att använda den befintliga containern skapar du databasen och användaren som root:

```sql
CREATE DATABASE bilverkstad;
CREATE USER 'bilverkstad'@'%' IDENTIFIED BY 'bilverkstad';
GRANT ALL PRIVILEGES ON bilverkstad.* TO 'bilverkstad'@'%';
```

Testerna behöver inte Docker, eftersom de kör mot H2 i minnet.

**I IntelliJ**

1. Öppna projektmappen. IntelliJ läser in `pom.xml` och hämtar beroendena.
2. Kör appen (MySQL måste vara igång): öppna `src/main/java/se/bilverkstad/Main.java` och klicka på den gröna pilen bredvid `main`.
3. Kör testerna: högerklicka på `src/test/java` och välj **Run 'All Tests'**.

**I terminalen**

```bash
mvn compile exec:java -Dexec.mainClass=se.bilverkstad.Main   # kör appen
mvn test                                                     # kör alla 14 tester
```

Databasen byggs om från grunden med testdata vid varje start, så appen ger samma resultat varje gång.

## Databasen

Åtta tabeller, normaliserade till 3NF.

```mermaid
erDiagram
    AGARE ||--o{ BIL : "äger"
    BILMODELL ||--o{ BIL : "är av modell"
    BIL ||--o{ SERVICEBESOK : "har"
    SERVICETYP ||--o{ SERVICEBESOK : "är av typ"
    SERVICEBESOK ||--o{ ANVAND_DEL : "använde"
    RESERVDEL ||--o{ ANVAND_DEL : "används i"
    RESERVDEL ||--o{ INKOP : "beställs i"

    AGARE {
        int agare_id PK
        varchar namn
        varchar telefon
        varchar mejl
    }
    BILMODELL {
        int modell_id PK
        varchar marke
        varchar modell
        varchar motorbeteckning
        varchar drivmedel
    }
    BIL {
        varchar regnr PK
        int modell_id FK
        int agare_id FK
        int arsmodell
    }
    SERVICETYP {
        int servicetyp_id PK
        varchar namn
        varchar innehall
        decimal pris
    }
    SERVICEBESOK {
        int besok_id PK
        varchar regnr FK
        int servicetyp_id FK
        date datum
        int matarstallning
        decimal pris
    }
    RESERVDEL {
        varchar artikelnr PK
        varchar namn
        decimal pris
        int lagersaldo
        int bestallningsgrans
        int bestallningsantal
    }
    ANVAND_DEL {
        int rad_id PK
        int besok_id FK
        varchar artikelnr FK
        int antal
        decimal styckpris
    }
    INKOP {
        int inkop_id PK
        varchar artikelnr FK
        int antal
        date datum
        varchar status
    }
```

**Designval**

- **Märke, modell, motor och drivmedel ligger i `bilmodell`**, inte i `bil`. De följer av modellvarianten, inte av regnumret (3NF). Varje variant är en egen rad, till exempel V90 T4 (bensin) och V90 T8 Recharge (laddhybrid). Årsmodellen hör till den enskilda bilen och ligger i `bil`.
- **Varje använd reservdel är en egen rad i `anvand_del`**, i stället för en lista i besöket (1NF).
- **Priset kopieras till besöket och till varje delrad.** Priset i `servicetyp` och `reservdel` är dagens pris, och priset på besöket är vad kunden betalade då. Gamla kvitton ändras därför inte när priserna höjs.
- **Senaste service sparas inte.** Den räknas fram med `MAX(datum)`, så att samma uppgift inte finns på två ställen.
- **Regler i databasen:** `CHECK` gör att priser och lagersaldo aldrig blir negativa. Främmande nycklar gör att en bil med servicehistorik inte kan tas bort. `ON DELETE CASCADE` gör att ett besöks delrader följer med när besöket tas bort.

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

## Projektets filer

```
bilverkstad/
├── docker-compose.yml                   startar MySQL med databasen bilverkstad
├── pom.xml                              Maven: Hibernate, MySQL-drivrutin, H2 (tester), JUnit
├── sql/fragor.sql                       LR6: SELECT, INSERT, UPDATE och DELETE
└── src/
    ├── main/
    │   ├── resources/META-INF/
    │   │   ├── persistence.xml          koppling till MySQL och lista över entiteterna
    │   │   ├── drop.sql                 tar bort tabellerna vid start
    │   │   ├── schema.sql               CREATE TABLE för alla 8 tabeller
    │   │   └── testdata.sql             testdata som läggs in vid start
    │   └── java/se/bilverkstad/
    │       ├── Main.java                kör igenom hela flödet och skriver ut resultatet
    │       ├── model/                   en entitetsklass per tabell
    │       ├── dao/
    │       │   ├── BilDao.java          CRUD för bilar
    │       │   ├── BilOversikt.java     en rad i bilöversikten (record)
    │       │   └── Transaktioner.java   begin, commit och rollback på ett ställe
    │       └── tjanst/
    │           ├── ServiceTjanst.java   registrera service, automatisk beställning, kvitto
    │           └── LagerTjanst.java     delar under gränsen, inköp, ta emot leverans
    └── test/java/se/bilverkstad/
        ├── TestDatabas.java             ny H2-databas i minnet för varje test
        ├── BilDaoTest.java              7 tester av CRUD
        └── ServiceTjanstTest.java       7 tester av service, lager och beställning
```

## Vad appen gör

| | Metod | Vad som händer |
|---|---|---|
| **C** | `BilDao.skapa` | Lägger till en bil med modell och ägare |
| **R** | `BilDao.hitta`, `BilDao.listaMedSenasteService` | Hämtar en bil, eller alla bilar med senaste service |
| **U** | `BilDao.bytAgare` | Bilen byter ägare |
| **D** | `BilDao.taBort` | Tar bort en bil, men bara om den saknar servicehistorik |
| | `ServiceTjanst.registreraService` | Sparar besöket och delarna, drar delarna från lagret och beställer automatiskt det som hamnat på eller under gränsen |
| | `ServiceTjanst.kvitto` | Service plus delar, med priserna från besöksdagen |
| | `LagerTjanst.taEmotLeverans` | Markerar ett inköp som `MOTTAGEN` och fyller på lagret |

En service registreras i **en transaktion**. Räcker inte lagret, eller går något annat fel, rullas allt tillbaka och ingenting sparas. En del beställs bara om det inte redan finns en öppen beställning av den.

### Utskrift från `Main` (förkortad)

```
== Registrera basservice på ABC123, ett oljefilter går åt
Kvitto, besök 5, ABC123, 2026-11-13
  Basservice                                  5000.00 kr
  OF-123 Oljefilter, 1 st × 189.00             189.00 kr
  Totalt                                      5189.00 kr

== Lager efter service: OF-123 har 3 st och beställdes automatiskt
  Under gränsen: OF-123 Oljefilter (189.00 kr, 3 i lager)
  Inköp 1: 20 st, 2026-11-13, BESTALLD av OF-123

== Allt eller inget: för många delar rullar tillbaka hela servicen
Nekad: Bara 22 st Oljefilter i lager, behöver 999

== D: ta bort bilar
GHI789 borttagen: true
Nekad: Bilen ABC123 har 1 servicebesök och kan inte tas bort
```

## Titta i databasen

I IntelliJ: öppna fliken **Database**, välj **+ → Data Source → MySQL** och ange:

- Host: `localhost`, port: `3306`, databas: `bilverkstad`
- Användare: `bilverkstad`, lösenord: `bilverkstad`

Frågorna i `sql/fragor.sql` kan köras därifrån.

**Varför H2 i testerna?** Testerna ska gå att köra utan Docker, och varje test ska få en egen tom databas. `TestDatabas` startar därför H2 i minnet med `MODE=MySQL`, så att samma `schema.sql` (med `AUTO_INCREMENT`) fungerar i båda databaserna.

## AI-verktyg

Jag använde Claude Code som stöd. Utifrån min databasmodell föreslog det en struktur för projektet: vilka paket och klasser som behövdes och i vilken ordning de skulle skrivas. SQL-filerna, `persistence.xml`, `pom.xml` och den här README:n togs fram med hjälp av verktyget. Java-koden har jag skrivit själv, steg för steg, med verktyget som handledare.

Getters, setters, konstruktorer och `toString()` genererade jag med IntelliJ:s **Alt+Insert** (Generate). Fälten och JPA-annoteringarna skrev jag för hand.
