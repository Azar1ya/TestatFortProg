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
    IBAN       varchar(22) not null
);

create table Kleidung
(
    Kleid_ID       int auto_increment primary key,
    Beschreibung   varchar(50) not null,
    Verfuegbarkeit boolean not null default true,
    Groesse        varchar(2)  not null,
    Geschlecht     varchar(1)  not null,
    Kleidungsart   varchar(3)  not null,
    Gruppenkostuem boolean     not null
);

create table Buchungen
(
    Buchung_ID   int auto_increment primary key,
    VAT_ID       int references Veranstaltungen (VAT_ID) not null,
    Taenzer_ID   int references Taenzer (Taenzer_ID) not null,
    Kleid_ID     int references Kleidung (Kleid_ID) not null,
    TeilDesTeams boolean                            not null,
    Gebuehr      decimal(10, 2)                     not null,
    CONSTRAINT uq_VAT_ID_Taenzer_ID unique (VAT_ID, Taenzer_ID)
);