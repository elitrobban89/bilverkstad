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
