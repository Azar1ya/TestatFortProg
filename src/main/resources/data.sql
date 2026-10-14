-- Befüllung der Tabellen
insert into Veranstaltungen (VAT_Name, Datum)
values ('Landesmeisterschaft Niedersachsen', '2026-11-09'),
       ('Winterfest Hannover Eröffnung', '2026-12-20'),
       ('Tanzsport in Ostwestfalen 2027', '2027-10-07'),
       ('Tag der offenen Tür', '2027-02-23'),
       ('Regionalturnier', '2027-04-20');

insert into Taenzer (Vorname, Nachname, Geschlecht, IBAN)
values ('Andrea', 'Baumann', 'w', 'DE92 1234 5678 9876 5432 10'),
       ('Lindsey', 'Unique', 'w', 'DE77 0123 4567 0000 8527 41'),
       ('Padme', 'Amidala', 'w', 'DE51 9876 5432 0001 5926 48'),
       ('Stepan', 'von Reptil', 'm', 'DE83 6543 2100 9865 3201 47'),
       ('Morkov', 'Rot', 'm', 'DE73 7946 1328 7946 1328 79'),
       ('Persik', 'Lecker', 'm', 'DE70 6549 8732 0261 5948 73');

insert into Kleidung (Beschreibung, Groesse,
                      Geschlecht, Kleidungsart, Gruppenkostuem)
values ('Aurora', 'M', 'w', 'Std', false),         -- женские
       ('Pocachontas', 'XS', 'w', 'Lat', false),
       ('Belle', 'S', 'w', 'Lat', false),

       ('Phoenix', 'XL', 'm', 'Lat', false),       -- мужские
       ('Drachen', 'L', 'm', 'Std', false),
       ('Wind', 'S', 'm', 'Std', false),

       ('Lilie-Formation', 'S', 'w', 'Lat', true), -- групповые
       ('Lilie-Formation', 'M', 'w', 'Lat', true),
       ('Lilie-Formation', 'L', 'w', 'Lat', true),
       ('Lilie-Formation', 'S', 'm', 'Lat', true),
       ('Lilie-Formation', 'M', 'm', 'Lat', true),
       ('Lilie-Formation', 'L', 'm', 'Lat', true);

insert into Buchungen (VAT_ID, Taenzer_ID,
                       Kleid_ID, TeilDesTeams, Gebuehr)
values (1, 1, 1, false, 50.00),
       (2, 4, 5, false, 50.00),
       (4, 2, 7, true, 0.00),
       (4, 6, 10, true, 0.00),
       (5, 3, 3, false, 50.00);

update Kleidung
set Verfuegbarkeit = false
where Kleid_ID in (1, 3, 5, 7, 10);