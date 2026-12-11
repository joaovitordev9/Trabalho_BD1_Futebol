-- =====================================================================
--  BANCO: cruzeiro_db  |  Tabelas: time, jogador, partida
--  MySQL 8.0+
-- =====================================================================

DROP DATABASE IF EXISTS cruzeiro_db;
CREATE DATABASE cruzeiro_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cruzeiro_db;

-- ---------------------------------------------------------------------
-- TIME: clubes de futebol
-- ---------------------------------------------------------------------
CREATE TABLE time (
    id             INT          NOT NULL AUTO_INCREMENT,
    nome           VARCHAR(100) NOT NULL,
    apelido        VARCHAR(50)  NULL,
    cidade         VARCHAR(100) NOT NULL,
    estadio        VARCHAR(100) NULL,
    data_fundacao  DATE         NULL,
    CONSTRAINT pk_time PRIMARY KEY (id),
    CONSTRAINT uq_time_nome UNIQUE (nome)
);

-- ---------------------------------------------------------------------
-- JOGADOR: cada jogador pertence a um time (N jogadores : 1 time)
-- ---------------------------------------------------------------------
CREATE TABLE jogador (
    id               INT          NOT NULL AUTO_INCREMENT,
    nome             VARCHAR(100) NOT NULL,
    posicao          ENUM('GOLEIRO','ZAGUEIRO','LATERAL','VOLANTE','MEIA','ATACANTE') NOT NULL,
    data_nascimento  DATE         NULL,
    nacionalidade    VARCHAR(50)  NOT NULL DEFAULT 'Brasil',
    time_id          INT          NOT NULL,
    CONSTRAINT pk_jogador PRIMARY KEY (id),
    CONSTRAINT fk_jogador_time FOREIGN KEY (time_id) REFERENCES time (id)
);

-- ---------------------------------------------------------------------
-- PARTIDA: confronto entre dois times (mandante e visitante)
--   gols NULL = partida ainda não disputada
--   O estádio NÃO fica aqui: é o estádio do mandante (evita
--   dependência transitiva -> 3FN).
-- ---------------------------------------------------------------------
CREATE TABLE partida (
    id              INT              NOT NULL AUTO_INCREMENT,
    mandante_id     INT              NOT NULL,
    visitante_id    INT              NOT NULL,
    gols_mandante   TINYINT UNSIGNED NULL,
    gols_visitante  TINYINT UNSIGNED NULL,
    data_partida    DATE             NOT NULL,
    competicao      VARCHAR(60)      NOT NULL,
    CONSTRAINT pk_partida PRIMARY KEY (id),
    CONSTRAINT fk_partida_mandante  FOREIGN KEY (mandante_id)  REFERENCES time (id),
    CONSTRAINT fk_partida_visitante FOREIGN KEY (visitante_id) REFERENCES time (id),
    CONSTRAINT ck_partida_times_diferentes CHECK (mandante_id <> visitante_id),
    -- placar completo ou vazio: nunca só um dos gols preenchido
    CONSTRAINT ck_partida_placar CHECK ((gols_mandante IS NULL) = (gols_visitante IS NULL))
);
