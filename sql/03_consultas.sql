-- =====================================================================
--  CONSULTAS (relatórios) — as mesmas que aparecem no menu "Relatórios"
-- =====================================================================
USE cruzeiro_db;
SET lc_time_names = 'pt_BR';  -- dias da semana e meses em português

-- =====================================================================
-- JUNÇÃO
-- =====================================================================

-- [1] Lista todos os jogadores com o nome, a cidade e o estádio do time a que pertencem.
SELECT j.nome AS jogador, j.posicao, t.nome AS time, t.cidade, t.estadio
FROM jogador j
INNER JOIN time t ON t.id = j.time_id
ORDER BY t.nome, j.posicao, j.nome;

-- [2] Mostra todas as partidas com o nome do mandante, do visitante, o placar e o estádio (do mandante).
SELECT DATE_FORMAT(p.data_partida, '%d/%m/%Y') AS data, p.competicao,
       m.nome AS mandante,
       CONCAT(IFNULL(p.gols_mandante, '-'), ' x ', IFNULL(p.gols_visitante, '-')) AS placar,
       v.nome AS visitante, m.estadio
FROM partida p
INNER JOIN time m ON m.id = p.mandante_id
INNER JOIN time v ON v.id = p.visitante_id
ORDER BY p.data_partida;

-- [3] Lista os jogadores estrangeiros com o time e a cidade onde jogaram.
SELECT j.nome AS jogador, j.nacionalidade, j.posicao, t.nome AS time, t.cidade
FROM jogador j
INNER JOIN time t ON t.id = j.time_id
WHERE j.nacionalidade <> 'Brasil'
ORDER BY j.nacionalidade, j.nome;

-- =====================================================================
-- GROUP BY / FUNÇÕES AGREGADAS / HAVING
-- =====================================================================

-- [4] Conta quantos jogadores do Cruzeiro existem em cada posição.
SELECT j.posicao, COUNT(*) AS quantidade
FROM jogador j
WHERE j.time_id = 1   -- 1 = Cruzeiro
GROUP BY j.posicao
ORDER BY quantidade DESC;

-- [5] Para cada competição, mostra o número de partidas disputadas, o total e a média de gols por jogo.
SELECT competicao,
       COUNT(*) AS partidas,
       SUM(gols_mandante + gols_visitante) AS total_gols,
       ROUND(AVG(gols_mandante + gols_visitante), 2) AS media_gols
FROM partida
WHERE gols_mandante IS NOT NULL
GROUP BY competicao
ORDER BY media_gols DESC;

-- [6] Mostra os times que jogaram pelo menos 2 partidas em casa, com os gols marcados e a média como mandante.
SELECT t.nome AS mandante,
       COUNT(*) AS jogos_em_casa,
       SUM(p.gols_mandante) AS gols_marcados,
       ROUND(AVG(p.gols_mandante), 2) AS media_gols
FROM partida p
INNER JOIN time t ON t.id = p.mandante_id
WHERE p.gols_mandante IS NOT NULL
GROUP BY t.id, t.nome
HAVING COUNT(*) >= 2
ORDER BY gols_marcados DESC;

-- =====================================================================
-- FUNÇÕES DE DATA
-- =====================================================================

-- [7] Calcula a idade atual de cada jogador do Cruzeiro a partir da data de nascimento.
SELECT j.nome AS jogador,
       DATE_FORMAT(j.data_nascimento, '%d/%m/%Y') AS nascimento,
       TIMESTAMPDIFF(YEAR, j.data_nascimento, CURDATE()) AS idade
FROM jogador j
WHERE j.time_id = 1   -- 1 = Cruzeiro
  AND j.data_nascimento IS NOT NULL
ORDER BY idade DESC;

-- [8] Lista as partidas do Cruzeiro em 2025 com o dia da semana e o mês por extenso.
SELECT DATE_FORMAT(p.data_partida, '%d/%m/%Y') AS data,
       DAYNAME(p.data_partida)   AS dia_semana,
       MONTHNAME(p.data_partida) AS mes,
       p.competicao
FROM partida p
WHERE YEAR(p.data_partida) = 2025
  AND (p.mandante_id = 1 OR p.visitante_id = 1)   -- 1 = Cruzeiro
ORDER BY p.data_partida;

-- [9] Mostra as próximas partidas (a partir de hoje) e quantos dias faltam para cada uma.
SELECT DATE_FORMAT(p.data_partida, '%d/%m/%Y') AS data,
       m.nome AS mandante, v.nome AS visitante, p.competicao,
       DATEDIFF(p.data_partida, CURDATE()) AS dias_restantes
FROM partida p
INNER JOIN time m ON m.id = p.mandante_id
INNER JOIN time v ON v.id = p.visitante_id
WHERE p.data_partida >= CURDATE()
ORDER BY p.data_partida;

-- =====================================================================
-- CONSULTAS ANINHADAS (subconsultas)
-- =====================================================================

-- [10] Encontra o jogador mais velho do Cruzeiro (menor data de nascimento do elenco).
SELECT j.nome AS jogador, j.posicao,
       DATE_FORMAT(j.data_nascimento, '%d/%m/%Y') AS nascimento
FROM jogador j
WHERE j.time_id = 1
  AND j.data_nascimento = (SELECT MIN(data_nascimento)
                           FROM jogador
                           WHERE time_id = 1);

-- [11] Lista os times que nunca enfrentaram o Cruzeiro (nem como mandante nem como visitante).
SELECT t.nome AS time, t.cidade
FROM time t
WHERE t.id <> 1
  AND t.id NOT IN (SELECT mandante_id  FROM partida WHERE visitante_id = 1
                   UNION
                   SELECT visitante_id FROM partida WHERE mandante_id  = 1);

-- [12] Mostra as partidas que tiveram mais gols do que a média de gols de todas as partidas disputadas.
SELECT DATE_FORMAT(p.data_partida, '%d/%m/%Y') AS data,
       m.nome AS mandante, p.gols_mandante, p.gols_visitante, v.nome AS visitante,
       p.gols_mandante + p.gols_visitante AS total_gols
FROM partida p
INNER JOIN time m ON m.id = p.mandante_id
INNER JOIN time v ON v.id = p.visitante_id
WHERE p.gols_mandante + p.gols_visitante >
      (SELECT AVG(gols_mandante + gols_visitante)
       FROM partida
       WHERE gols_mandante IS NOT NULL)
ORDER BY total_gols DESC;
