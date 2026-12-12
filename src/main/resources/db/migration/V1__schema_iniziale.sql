-- Schema iniziale di MoneyStats (PostgreSQL).
-- Ogni conto, categoria, hashtag e movimento appartiene a un utente.

-- Le sequence avanzano di 50 come l'allocationSize delle entity:
-- Hibernate riserva 50 id alla volta e può inserire i movimenti a blocchi.
CREATE SEQUENCE seq_utente START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE seq_conto START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE seq_categoria START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE seq_hashtag START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE seq_movimento START WITH 1 INCREMENT BY 50;

CREATE TABLE utente
(
    id_utente BIGINT PRIMARY KEY,
    nome      VARCHAR(50)  NOT NULL,
    cognome   VARCHAR(50)  NOT NULL,
    username  VARCHAR(50)  NOT NULL,
    password  VARCHAR(255) NOT NULL,
    ruolo     VARCHAR(20)  NOT NULL,
    CONSTRAINT uk_utente_username UNIQUE (username),
    CONSTRAINT ck_utente_ruolo CHECK (ruolo IN ('ADMIN', 'GENERIC'))
);

CREATE TABLE conto
(
    id_conto    BIGINT PRIMARY KEY,
    id_utente   BIGINT      NOT NULL REFERENCES utente (id_utente),
    descrizione VARCHAR(50) NOT NULL,
    CONSTRAINT uk_conto UNIQUE (id_utente, descrizione)
);

CREATE TABLE categoria
(
    id_categoria BIGINT PRIMARY KEY,
    id_utente    BIGINT      NOT NULL REFERENCES utente (id_utente),
    categoria    VARCHAR(50) NOT NULL,
    CONSTRAINT uk_categoria UNIQUE (id_utente, categoria)
);

CREATE TABLE hashtag
(
    id_hashtag BIGINT PRIMARY KEY,
    id_utente  BIGINT      NOT NULL REFERENCES utente (id_utente),
    hashtag    VARCHAR(50) NOT NULL,
    CONSTRAINT uk_hashtag UNIQUE (id_utente, hashtag)
);

CREATE TABLE movimento
(
    id_movimento BIGINT PRIMARY KEY,
    id_utente    BIGINT         NOT NULL REFERENCES utente (id_utente),
    data         DATE           NOT NULL,
    tipologia    VARCHAR(10)    NOT NULL,
    titolo       VARCHAR(100)   NOT NULL,
    importo      NUMERIC(12, 2) NOT NULL,
    commento     VARCHAR(255),
    id_conto     BIGINT         NOT NULL REFERENCES conto (id_conto),
    id_categoria BIGINT REFERENCES categoria (id_categoria),
    id_hashtag   BIGINT REFERENCES hashtag (id_hashtag),
    CONSTRAINT ck_movimento_tipologia CHECK (tipologia IN ('ENTRATA', 'USCITA')),
    -- NULLS NOT DISTINCT: due movimenti senza categoria ma per il resto uguali sono duplicati
    CONSTRAINT uk_movimento UNIQUE NULLS NOT DISTINCT (id_utente, id_conto, data, importo, titolo, id_categoria)
);

-- Tutte le ricerche filtrano per utente e periodo
CREATE INDEX ix_movimento_utente_data ON movimento (id_utente, data);
