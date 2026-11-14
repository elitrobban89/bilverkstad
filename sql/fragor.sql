-- SQL-frågor för inlämningsuppgift 3 (LR6): hämta, lägga till, ändra och ta bort.
-- Körs mot en databas som skapats med META-INF/schema.sql och META-INF/testdata.sql.

-- ===== Hämta =====

-- Alla bilar med märke, ägare och senaste service.
-- LEFT JOIN gör att bilar som aldrig varit inne också kommer med (senaste_service blir NULL).
SELECT b.regnr, m.marke, m.modell, a.namn AS agare,
       MAX(s.datum) AS senaste_service
FROM bil b
JOIN bilmodell m ON m.modell_id = b.modell_id
JOIN agare a     ON a.agare_id  = b.agare_id
LEFT JOIN servicebesok s ON s.regnr = b.regnr
GROUP BY b.regnr, m.marke, m.modell, a.namn
ORDER BY b.regnr;

-- Delar som behöver beställas
SELECT artikelnr, namn, lagersaldo, bestallningsgrans
FROM reservdel
WHERE lagersaldo <= bestallningsgrans;

-- ===== Lägga till =====

-- En basservice på ABC123 där ett oljefilter gick åt.
-- Priserna kopieras från servicetyp och reservdel, så kvittot inte ändras om priserna höjs.
INSERT INTO servicebesok (regnr, servicetyp_id, datum, matarstallning, pris)
SELECT 'ABC123', servicetyp_id, DATE '2026-11-13', 18200, pris
FROM servicetyp WHERE servicetyp_id = 1;

-- Besöket ovan får id 5, eftersom testdatan redan har fyra besök (id 1–4)
INSERT INTO anvand_del (besok_id, artikelnr, antal, styckpris)
SELECT 5, artikelnr, 1, pris
FROM reservdel WHERE artikelnr = 'OF-123';

UPDATE reservdel SET lagersaldo = lagersaldo - 1 WHERE artikelnr = 'OF-123';

-- Hämta: vad besöket kostade, service plus delar
SELECT t.namn, s.pris + COALESCE(SUM(d.antal * d.styckpris), 0) AS totalt
FROM servicebesok s
JOIN servicetyp t      ON t.servicetyp_id = s.servicetyp_id
LEFT JOIN anvand_del d ON d.besok_id = s.besok_id
WHERE s.besok_id = 5
GROUP BY t.namn, s.pris;

-- ===== Ändra =====

-- Bilen byter ägare
UPDATE bil SET agare_id = 2 WHERE regnr = 'ABC123';

-- Basservice blir dyrare. Gamla besök behåller sitt pris.
UPDATE servicetyp SET pris = 5500 WHERE servicetyp_id = 1;

-- ===== Ta bort =====

-- Ett felregistrerat besök. Delraderna i anvand_del följer med (ON DELETE CASCADE).
DELETE FROM servicebesok WHERE besok_id = 5;
