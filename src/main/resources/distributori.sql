CREATE DATABASE IF NOT EXISTS gestione_distributori;


USE gestione_distributori;

CREATE TABLE distributori (
    id VARCHAR(50) PRIMARY KEY,
    latitudine DOUBLE NOT NULL,
    longitudine DOUBLE NOT NULL,
    stato ENUM('ATTIVO','MANUTENZIONE','GUASTO') NOT NULL DEFAULT 'ATTIVO',
    last_heartbeat DATETIME NULL
);



