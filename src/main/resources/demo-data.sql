-- Befüllung der Tabellen
insert into Veranstaltungen (VAT_Name, Datum)
values ('Ohne Veranstaltung', '9999-12-31'),
('Landesmeisterschaft Niedersachsen', '2026-11-09'),
('Winterfest Hannover Eröffnung', '2026-12-20'),
('Tanzsport in Ostwestfalen 2027', '2027-10-07'),
('Tag der offenen Tür', '2027-02-23'),
('Regionalturnier', '2027-04-20');

insert into Taenzer (Vorname, Nachname, Geschlecht, IBAN)
values ('Andrea', 'Baumann', 'w', 'DE92123456789876543210'),
       ('Lindsey', 'Unique', 'w', 'DE77012345670000852741'),
       ('Padme', 'Amidala', 'w', 'DE51987654320001592648'),
       ('Stepan', 'von Reptil', 'm', 'DE83654321009865320147'),
       ('Morkov', 'Rot', 'm', 'DE73794613287946132879'),
       ('Persik', 'Lecker', 'm', 'DE70654987320261594873');

insert into Kleidung (Beschreibung, Groesse,
                      Geschlecht, Kleidungsart, Gruppenkostuem)
values ('Aurora', 'M', 'w', 'Std', false),         -- weiblich
       ('Pocahontas', 'XS', 'w', 'Lat', false),
       ('Belle', 'S', 'w', 'Lat', false),

       ('Phoenix', 'XL', 'm', 'Lat', false),       -- männlich
       ('Drachen', 'L', 'm', 'Std', false),
       ('Wind', 'S', 'm', 'Std', false),

       ('Lilie-Formation', 'S', 'w', 'Lat', true); -- für Gruppen

insert into Kleidung (Beschreibung, Groesse, Geschlecht, Kleidungsart, Gruppenkostuem)
values ('Cinderella', 'S', 'w', 'Std', false),             -- weiblich
       ('Rapunzel', 'M', 'w', 'Lat', false),
       ('Arielle', 'XS', 'w', 'Lat', false),
       ('Jasmin', 'S', 'w', 'Lat', false),
       ('Mulan', 'M', 'w', 'Std', false),
       ('Tiana', 'L', 'w', 'Std', false),
       ('Elsa', 'S', 'w', 'Std', false),
       ('Merida', 'M', 'w', 'Lat', false),
       ('Schneewittchen', 'L', 'w', 'Std', false),
       ('Esmeralda', 'XS', 'w', 'Lat', false),
       ('Mondgöttin', 'M', 'w', 'Std', false),
       ('Feuervogel', 'XL', 'w', 'Lat', false),

       ('Aladdin', 'L', 'm', 'Lat', false),                -- männlich
       ('Simba', 'M', 'm', 'Lat', false),
       ('Herkules', 'XL', 'm', 'Std', false),
       ('Tarzan', 'L', 'm', 'Lat', false),
       ('Prinz Eric', 'M', 'm', 'Std', false),
       ('Gaston', 'XL', 'm', 'Std', false),
       ('Sturmwolke', 'S', 'm', 'Std', false),
       ('Zauberer', 'L', 'm', 'Std', false),
       ('Seeräuber', 'M', 'm', 'Lat', false),
       ('Phantom', 'XL', 'm', 'Std', false),
       ('Piratenkapitän', 'L', 'm', 'Lat', false),
       ('Waldgeist', 'XS', 'm', 'Lat', false),

       ('Rosen-Formation', 'S', 'w', 'Std', true),         -- für Gruppen
       ('Sternenregen-Formation', 'M', 'w', 'Lat', true),
       ('Meereswellen-Formation', 'XS', 'w', 'Lat', true),
       ('Schwarzer-Schwan-Gruppe', 'M', 'w', 'Std', true),
       ('Feuertänzer-Formation', 'L', 'm', 'Lat', true),
       ('Ritter-Formation', 'L', 'm', 'Std', true);

insert into Buchungen (VAT_ID, Taenzer_ID,
                       Kleid_ID, TeilDesTeams, Gebuehr)
values (1, 1, 1, false, 50.00),
       (2, 4, 5, false, 50.00),
       (4, 2, 7, true, 0.00),
       (4, 6, 4, false, 50.00),
       (5, 3, 3, false, 50.00);

update Kleidung
set Verfuegbarkeit = false
where Kleid_ID in (1, 3, 4, 5, 7);