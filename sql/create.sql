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
