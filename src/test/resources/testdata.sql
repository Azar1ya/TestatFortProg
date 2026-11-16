-- Testdaten ausschließlich für automatisierte Tests (In-Memory-Datenbank).
-- Datumsangaben sind RELATIV zu heute, damit die Fachregel "mindestens 1 Woche im Voraus"
-- auch in Zukunft zuverlässig getestet werden kann.

insert into Veranstaltungen (VAT_Name, Datum)
values ('Ohne Veranstaltung', '9999-12-31'),                       -- ID 1: Leihe ohne Termin
       ('Landesmeisterschaft (vergangen)', dateadd('DAY', -30, current_date)),  -- ID 2: nicht mehr buchbar
       ('Winterfest (zu kurzfristig)', dateadd('DAY', 3, current_date)),        -- ID 3: weniger als 1 Woche
       ('Tanzsport in Ostwestfalen', dateadd('MONTH', 2, current_date)),        -- ID 4: buchbar
       ('Tag der offenen Tür', dateadd('MONTH', 4, current_date)),              -- ID 5: buchbar
       ('Regionalturnier', dateadd('MONTH', 8, current_date));                  -- ID 6: buchbar

insert into Taenzer (Vorname, Nachname, Geschlecht, IBAN)
values ('Andrea', 'Baumann', 'w', 'DE92123456789876543210'),   -- ID 1
       ('Lindsey', 'Unique', 'w', 'DE77012345670000852741'),   -- ID 2
       ('Padme', 'Amidala', 'w', 'DE51987654320001592648'),    -- ID 3
       ('Stepan', 'von Reptil', 'm', 'DE83654321009865320147'),-- ID 4
       ('Morkov', 'Rot', 'm', 'DE73794613287946132879'),       -- ID 5 (hat keine Buchung)
       ('Persik', 'Lecker', 'm', 'DE70654987320261594873');    -- ID 6

insert into Kleidung (Beschreibung, Groesse, Geschlecht, Kleidungsart, Gruppenkostuem)
values ('Aurora', 'M', 'w', 'Std', false),          -- ID 1
       ('Pocahontas', 'XS', 'w', 'Lat', false),     -- ID 2
       ('Belle', 'S', 'w', 'Lat', false),           -- ID 3
       ('Phoenix', 'XL', 'm', 'Lat', false),        -- ID 4
       ('Drachen', 'L', 'm', 'Std', false),         -- ID 5
       ('Wind', 'S', 'm', 'Std', false),            -- ID 6 (frei, Einzelkostüm)
       ('Lilie-Formation', 'S', 'w', 'Lat', true),  -- ID 7
       ('Lilie-Formation', 'M', 'w', 'Lat', true),  -- ID 8
       ('Lilie-Formation', 'L', 'w', 'Lat', true),  -- ID 9
       ('Lilie-Formation', 'S', 'm', 'Lat', true),  -- ID 10
       ('Lilie-Formation', 'M', 'm', 'Lat', true),  -- ID 11 (frei, Gruppenkostüm)
       ('Lilie-Formation', 'L', 'm', 'Lat', true);  -- ID 12

insert into Buchungen (VAT_ID, Taenzer_ID, Kleid_ID, TeilDesTeams, Gebuehr)
values (1, 1, 1, false, 50.00),
       (2, 4, 5, false, 50.00),
       (4, 2, 7, true, 0.00),
       (4, 6, 10, true, 0.00),
       (5, 3, 3, false, 50.00);

-- Gebuchte Kleidung ist nicht mehr verfügbar
update Kleidung
set Verfuegbarkeit = false
where Kleid_ID in (1, 3, 5, 7, 10);