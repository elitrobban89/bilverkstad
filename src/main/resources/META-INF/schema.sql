CREATE TABLE agare (
                       agare_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       namn     VARCHAR(100) NOT NULL,
                       telefon  VARCHAR(20),
                       mejl     VARCHAR(100) UNIQUE
);

CREATE TABLE bilmodell (
                           modell_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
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
                            servicetyp_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                            namn          VARCHAR(50) NOT NULL UNIQUE,
                            innehall      VARCHAR(500),
                            pris          DECIMAL(10,2) NOT NULL CHECK (pris >= 0)
);

CREATE TABLE servicebesok (
                              besok_id       INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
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
                            rad_id    INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                            besok_id  INT NOT NULL,
                            artikelnr VARCHAR(20) NOT NULL,
                            antal     INT NOT NULL CHECK (antal > 0),
                            styckpris DECIMAL(10,2) NOT NULL CHECK (styckpris >= 0),
                            UNIQUE (besok_id, artikelnr),
                            FOREIGN KEY (besok_id)  REFERENCES servicebesok(besok_id) ON DELETE CASCADE,
                            FOREIGN KEY (artikelnr) REFERENCES reservdel(artikelnr)
);

CREATE TABLE inkop (
                       inkop_id  INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       artikelnr VARCHAR(20) NOT NULL,
                       antal     INT NOT NULL CHECK (antal > 0),
                       datum     DATE NOT NULL,
                       status    VARCHAR(10) NOT NULL DEFAULT 'BESTALLD',
                       FOREIGN KEY (artikelnr) REFERENCES reservdel(artikelnr)
);