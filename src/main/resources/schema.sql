-- Löschung, falls Tabellen vorhanden
drop table if exists Buchung, Kleidung, Taenzer, Veranstaltungen;

-- Erstellung der Tabellen
create table Veranstaltungen
(
    VAT_ID   int auto_increment primary key,
    VAT_Name varchar(50),
    Datum    date
);

create table Taenzer
(
    Taenzer_ID int auto_increment primary key,
    Vorname    varchar(30),
    Nachname   varchar(30),
    Geschlecht varchar(1),
    IBAN       varchar(27)
);

create table Kleidung
(
    Kleid_ID       int auto_increment primary key,
    Beschreibung   varchar(50),
    Verfuegbarkeit boolean default true,
    Groesse        varchar(2),
    Geschlecht     varchar(1),
    Kleidungsart   varchar(3) Gruppenkostuem boolean;

create table Buchungen
(
    VAT_ID       int references Veranstaltungen (VAT_ID),
    Taenzer_ID   int references Taenzer (Taenzer_ID),
    Kleid_ID     int references Kleidung (Kleid_ID),
    TeilDesTeams boolean,
    Gebuehr      decimal(10, 2)
        primary key (VAT_ID, Taenzer_ID)
);