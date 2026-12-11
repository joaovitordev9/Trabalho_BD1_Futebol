-- =====================================================================
--  POVOAMENTO (mínimo de 10 registros por tabela)
--  Times: dados reais. Jogadores: ídolos reais, cadastrados no clube
--  em que viraram ídolo. Partidas: FICTÍCIAS, só para os relatórios.
-- =====================================================================
USE cruzeiro_db;

-- ---------------------------------------------------------------- TIMES (12)
INSERT INTO time (id, nome, apelido, cidade, estadio, data_fundacao) VALUES
( 1, 'Cruzeiro Esporte Clube',            'Raposa',            'Belo Horizonte', 'Mineirão',            '1921-01-02'),
( 2, 'Clube Atlético Mineiro',            'Galo',              'Belo Horizonte', 'Arena MRV',           '1908-03-25'),
( 3, 'América Futebol Clube',             'Coelho',            'Belo Horizonte', 'Arena Independência', '1912-04-30'),
( 4, 'Clube de Regatas do Flamengo',      'Mengão',            'Rio de Janeiro', 'Maracanã',            '1895-11-17'),
( 5, 'Sociedade Esportiva Palmeiras',     'Verdão',            'São Paulo',      'Allianz Parque',      '1914-08-26'),
( 6, 'Sport Club Corinthians Paulista',   'Timão',             'São Paulo',      'Neo Química Arena',   '1910-09-01'),
( 7, 'Santos Futebol Clube',              'Peixe',             'Santos',         'Vila Belmiro',        '1912-04-14'),
( 8, 'São Paulo Futebol Clube',           'Tricolor Paulista', 'São Paulo',      'MorumBIS',            '1930-01-25'),
( 9, 'Grêmio Foot-Ball Porto Alegrense',  'Imortal',           'Porto Alegre',   'Arena do Grêmio',     '1903-09-15'),
(10, 'Sport Club Internacional',          'Colorado',          'Porto Alegre',   'Beira-Rio',           '1909-04-04'),
(11, 'Fluminense Football Club',          'Flu',               'Rio de Janeiro', 'Maracanã',            '1902-07-21'),
(12, 'Club de Regatas Vasco da Gama',     'Gigante da Colina', 'Rio de Janeiro', 'São Januário',        '1898-08-21');

-- ------------------------------------------------------------- JOGADORES (30)
INSERT INTO jogador (nome, posicao, data_nascimento, nacionalidade, time_id) VALUES
-- Cruzeiro
('Raul Plassmann',  'GOLEIRO',  '1944-09-27', 'Brasil',    1),
('Fábio',           'GOLEIRO',  '1980-09-30', 'Brasil',    1),
('Cássio',          'GOLEIRO',  '1987-06-06', 'Brasil',    1),
('Ruy Cabeção',     'LATERAL',  NULL,         'Brasil',    1), -- TODO: conferir data de nascimento
('Sorín',           'LATERAL',  '1976-05-05', 'Argentina', 1),
('Dedé',            'ZAGUEIRO', '1988-07-01', 'Brasil',    1),
('Ricardinho',      'VOLANTE',  '1976-06-24', 'Brasil',    1),
('Lucas Silva',     'VOLANTE',  '1993-02-16', 'Brasil',    1),
('Gerson',          'MEIA',     '1997-05-20', 'Brasil',    1),
('Dirceu Lopes',    'MEIA',     '1946-09-03', 'Brasil',    1),
('Alex',            'MEIA',     '1977-09-14', 'Brasil',    1),
('Everton Ribeiro', 'MEIA',     '1989-04-10', 'Brasil',    1),
('Ricardo Goulart', 'MEIA',     '1991-06-05', 'Brasil',    1),
('Arrascaeta',      'MEIA',     '1994-06-01', 'Uruguai',   1),
('Thiago Neves',    'MEIA',     '1985-02-27', 'Brasil',    1),
('Matheus Pereira', 'MEIA',     '1996-05-05', 'Brasil',    1),
('Tostão',          'ATACANTE', '1947-01-25', 'Brasil',    1),
('Ronaldo',         'ATACANTE', '1976-09-18', 'Brasil',    1),
('Marcelo Moreno',  'ATACANTE', '1987-06-18', 'Bolívia',   1),
('Kaio Jorge',      'ATACANTE', '2002-01-24', 'Brasil',    1),
-- Ídolos de outros clubes
('Reinaldo',        'ATACANTE', '1957-01-11', 'Brasil',    2),
('Zico',            'MEIA',     '1953-03-03', 'Brasil',    4),
('Marcos',          'GOLEIRO',  '1973-08-04', 'Brasil',    5),
('Sócrates',        'MEIA',     '1954-02-19', 'Brasil',    6),
('Pelé',            'ATACANTE', '1940-10-23', 'Brasil',    7),
('Rogério Ceni',    'GOLEIRO',  '1973-01-22', 'Brasil',    8),
('Renato Gaúcho',   'ATACANTE', '1962-09-09', 'Brasil',    9),
('Falcão',          'VOLANTE',  '1953-10-16', 'Brasil',   10),
('Fred',            'ATACANTE', '1983-10-03', 'Brasil',   11),
('Diego Tardelli',  'ATACANTE', '1985-05-10', 'Brasil',    2);

-- ------------------------------------------------- PARTIDAS (15, FICTÍCIAS)
INSERT INTO partida (mandante_id, visitante_id, gols_mandante, gols_visitante, data_partida, competicao) VALUES
( 1,  2, 2, 1, '2025-02-16', 'Campeonato Mineiro'),
( 3,  1, 0, 0, '2025-03-02', 'Campeonato Mineiro'),
( 1,  4, 1, 0, '2025-05-18', 'Brasileirão'),
( 5,  1, 2, 2, '2025-06-01', 'Brasileirão'),
( 1,  6, 3, 1, '2025-07-27', 'Brasileirão'),
( 7,  1, 1, 2, '2025-08-10', 'Brasileirão'),
( 1,  8, 1, 1, '2025-08-27', 'Copa do Brasil'),
( 9,  1, 2, 0, '2025-09-21', 'Brasileirão'),
( 1, 10, 4, 0, '2025-10-19', 'Brasileirão'),
( 2,  1, 0, 1, '2025-11-09', 'Brasileirão'),
( 2,  3, 1, 1, '2026-02-08', 'Campeonato Mineiro'),
( 1, 11, 2, 1, '2026-03-15', 'Brasileirão'),
( 4,  5, 3, 2, '2026-04-12', 'Brasileirão'),
( 1,  2, NULL, NULL, '2027-02-07', 'Campeonato Mineiro'),
( 6,  1, NULL, NULL, '2027-04-18', 'Brasileirão');
