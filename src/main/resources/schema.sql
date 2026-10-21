-- Löschung, falls Tabellen vorhanden
DROP TABLE IF EXISTS Buchungen CASCADE;
DROP TABLE IF EXISTS Kleidung CASCADE;
DROP TABLE IF EXISTS Taenzer CASCADE;
DROP TABLE IF EXISTS Veranstaltungen CASCADE;

-- Erstellung der Tabellen
create table Veranstaltungen
(
    VAT_ID   int auto_increment primary key,
    VAT_Name varchar(50) not null,
    Datum    date        not null
);

create table Taenzer
(
    Taenzer_ID int auto_increment primary key,
    Vorname    varchar(30) not null,
    Nachname   varchar(30) not null,
    Geschlecht varchar(1)  not null,
    IBAN       varchar(27)
);

create table Kleidung
(
    Kleid_ID       int auto_increment primary key,
    Beschreibung   varchar(50) not null,
    Verfuegbarkeit boolean default true,
    Groesse        varchar(2)  not null,
    Geschlecht     varchar(1)  not null,
    Kleidungsart   varchar(3)  not null,
    Gruppenkostuem boolean     not null
);

-- TODO можно ли прийти со своим платьем/костюмом?
--  Если нет, то надо и Kleid_ID сделать нот нуль
create table Buchungen
(
    VAT_ID       int references Veranstaltungen (VAT_ID),
    Taenzer_ID   int references Taenzer (Taenzer_ID),
    Kleid_ID     int references Kleidung (Kleid_ID) not null,
    TeilDesTeams boolean                            not null,
    Gebuehr      decimal(10, 2)                     not null,
    primary key (VAT_ID, Taenzer_ID)
);