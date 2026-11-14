INSERT INTO agare (namn, telefon, mejl) VALUES ('Anna Svensson', '070-123 45 67', 'anna@exempel.se');
INSERT INTO agare (namn, telefon, mejl) VALUES ('Erik Holm', '073-987 65 43', 'erik@exempel.se');

INSERT INTO bilmodell (marke, modell) VALUES ('Volvo', 'V70');
INSERT INTO bilmodell (marke, modell) VALUES ('Toyota', 'Corolla');

INSERT INTO bil (regnr, modell_id, agare_id, arsmodell) VALUES ('ABC123', 1, 1, 2015);
INSERT INTO bil (regnr, modell_id, agare_id, arsmodell) VALUES ('DEF456', 2, 2, 2019);

INSERT INTO servicetyp (namn, innehall, pris)
VALUES ('Basservice', 'Oljebyte, oljefilter, luftfilter, kontroll av bromsar och däck', 5000);
INSERT INTO servicetyp (namn, innehall, pris)
VALUES ('Stor service', 'Basservice plus tändstift, kupéfilter och bromsvätska', 8500);

INSERT INTO reservdel (artikelnr, namn, pris, lagersaldo, bestallningsgrans, bestallningsantal)
VALUES ('OF-123', 'Oljefilter', 189, 4, 3, 20);
INSERT INTO reservdel (artikelnr, namn, pris, lagersaldo, bestallningsgrans, bestallningsantal)
VALUES ('LF-200', 'Luftfilter', 249, 10, 3, 15);
INSERT INTO reservdel (artikelnr, namn, pris, lagersaldo, bestallningsgrans, bestallningsantal)
VALUES ('OLJA-5W30', 'Motorolja 5W-30, 1 liter', 119, 40, 10, 60);
