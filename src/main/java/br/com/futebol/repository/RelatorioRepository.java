package br.com.futebol.repository;

import br.com.futebol.database.ConexaoMySQL;
import br.com.futebol.model.Consulta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Os 12 relatórios: um método por relatório, cada um com o seu SQL
 * (o mesmo de sql/03_consultas.sql; se mudar um, mude o outro).
 * Cada método devolve uma tabela: primeira linha = nomes das colunas.
 */
public class RelatorioRepository {

    private static final String JUNCAO = "JUNÇÃO";
    private static final String AGRUPAMENTO = "GROUP BY / FUNÇÕES AGREGADAS / HAVING";
    private static final String DATAS = "FUNÇÕES DE DATA";
    private static final String ANINHADAS = "CONSULTAS ANINHADAS (subconsultas)";

    /** Lista os relatórios disponíveis, para o menu. */
    public List<Consulta> listar() {
        return List.of(
                new Consulta(1, JUNCAO, "Lista todos os jogadores com o nome, a cidade e o estádio do time a que pertencem."),
                new Consulta(2, JUNCAO, "Mostra todas as partidas com o nome do mandante, do visitante, o placar e o estádio (do mandante)."),
                new Consulta(3, JUNCAO, "Lista os jogadores estrangeiros com o time e a cidade onde jogaram."),
                new Consulta(4, AGRUPAMENTO, "Conta quantos jogadores do Cruzeiro existem em cada posição."),
                new Consulta(5, AGRUPAMENTO, "Para cada competição, mostra o número de partidas disputadas, o total e a média de gols por jogo."),
                new Consulta(6, AGRUPAMENTO, "Mostra os times que jogaram pelo menos 2 partidas em casa, com os gols marcados e a média como mandante."),
                new Consulta(7, DATAS, "Calcula a idade atual de cada jogador do Cruzeiro a partir da data de nascimento."),
                new Consulta(8, DATAS, "Lista as partidas do Cruzeiro em 2025 com o dia da semana e o mês por extenso."),
                new Consulta(9, DATAS, "Mostra as próximas partidas (a partir de hoje) e quantos dias faltam para cada uma."),
                new Consulta(10, ANINHADAS, "Encontra o jogador mais velho do Cruzeiro (menor data de nascimento do elenco)."),
                new Consulta(11, ANINHADAS, "Lista os times que nunca enfrentaram o Cruzeiro (nem como mandante nem como visitante)."),
                new Consulta(12, ANINHADAS, "Mostra as partidas que tiveram mais gols do que a média de gols de todas as partidas disputadas."));
    }

    // =============================== JUNÇÃO ===============================

    // [1]
    public List<String[]> jogadoresComTime() {
        String sql = """
                SELECT j.nome AS jogador, j.posicao, t.nome AS time, t.cidade, t.estadio
                FROM jogador j
                INNER JOIN time t ON t.id = j.time_id
                ORDER BY t.nome, j.posicao, j.nome
                """;
        return executar(sql, "jogadores com o time");
    }

    // [2] A tabela time entra duas vezes: mandante (m) e visitante (v)
    public List<String[]> partidasComPlacar() {
        String sql = """
                SELECT DATE_FORMAT(p.data_partida, '%d/%m/%Y') AS data, p.competicao,
                       m.nome AS mandante,
                       CONCAT(IFNULL(p.gols_mandante, '-'), ' x ', IFNULL(p.gols_visitante, '-')) AS placar,
                       v.nome AS visitante, m.estadio
                FROM partida p
                INNER JOIN time m ON m.id = p.mandante_id
                INNER JOIN time v ON v.id = p.visitante_id
                ORDER BY p.data_partida
                """;
        return executar(sql, "partidas com placar");
    }

    // [3]
    public List<String[]> jogadoresEstrangeiros() {
        String sql = """
                SELECT j.nome AS jogador, j.nacionalidade, j.posicao, t.nome AS time, t.cidade
                FROM jogador j
                INNER JOIN time t ON t.id = j.time_id
                WHERE j.nacionalidade <> 'Brasil'
                ORDER BY j.nacionalidade, j.nome
                """;
        return executar(sql, "jogadores estrangeiros");
    }

    // ============================== GROUP BY ==============================

    // [4]
    public List<String[]> jogadoresPorPosicao() {
        String sql = """
                SELECT j.posicao, COUNT(*) AS quantidade
                FROM jogador j
                WHERE j.time_id = 1
                GROUP BY j.posicao
                ORDER BY quantidade DESC
                """;
        return executar(sql, "jogadores por posição");
    }

    // [5]
    public List<String[]> golsPorCompeticao() {
        String sql = """
                SELECT competicao,
                       COUNT(*) AS partidas,
                       SUM(gols_mandante + gols_visitante) AS total_gols,
                       ROUND(AVG(gols_mandante + gols_visitante), 2) AS media_gols
                FROM partida
                WHERE gols_mandante IS NOT NULL
                GROUP BY competicao
                ORDER BY media_gols DESC
                """;
        return executar(sql, "gols por competição");
    }

    // [6]
    public List<String[]> timesComJogosEmCasa() {
        String sql = """
                SELECT t.nome AS mandante,
                       COUNT(*) AS jogos_em_casa,
                       SUM(p.gols_mandante) AS gols_marcados,
                       ROUND(AVG(p.gols_mandante), 2) AS media_gols
                FROM partida p
                INNER JOIN time t ON t.id = p.mandante_id
                WHERE p.gols_mandante IS NOT NULL
                GROUP BY t.id, t.nome
                HAVING COUNT(*) >= 2
                ORDER BY gols_marcados DESC
                """;
        return executar(sql, "times com jogos em casa");
    }

    // =========================== FUNÇÕES DE DATA ===========================

    // [7]
    public List<String[]> idadeDosJogadores() {
        String sql = """
                SELECT j.nome AS jogador,
                       DATE_FORMAT(j.data_nascimento, '%d/%m/%Y') AS nascimento,
                       TIMESTAMPDIFF(YEAR, j.data_nascimento, CURDATE()) AS idade
                FROM jogador j
                WHERE j.time_id = 1   -- 1 = Cruzeiro
                  AND j.data_nascimento IS NOT NULL
                ORDER BY idade DESC
                """;
        return executar(sql, "idade dos jogadores");
    }

    // [8] Dia e mês saem em português por causa do lc_time_names (ConexaoMySQL)
    public List<String[]> partidasDe2025() {
        String sql = """
                SELECT DATE_FORMAT(p.data_partida, '%d/%m/%Y') AS data,
                       DAYNAME(p.data_partida)   AS dia_semana,
                       MONTHNAME(p.data_partida) AS mes,
                       p.competicao
                FROM partida p
                WHERE YEAR(p.data_partida) = 2025
                  AND (p.mandante_id = 1 OR p.visitante_id = 1)   -- 1 = Cruzeiro
                ORDER BY p.data_partida
                """;
        return executar(sql, "partidas de 2025");
    }

    // [9]
    public List<String[]> proximasPartidas() {
        String sql = """
                SELECT DATE_FORMAT(p.data_partida, '%d/%m/%Y') AS data,
                       m.nome AS mandante, v.nome AS visitante, p.competicao,
                       DATEDIFF(p.data_partida, CURDATE()) AS dias_restantes
                FROM partida p
                INNER JOIN time m ON m.id = p.mandante_id
                INNER JOIN time v ON v.id = p.visitante_id
                WHERE p.data_partida >= CURDATE()
                ORDER BY p.data_partida
                """;
        return executar(sql, "próximas partidas");
    }

    // ========================= CONSULTAS ANINHADAS =========================

    // [10]
    public List<String[]> jogadorMaisVelho() {
        String sql = """
                SELECT j.nome AS jogador, j.posicao,
                       DATE_FORMAT(j.data_nascimento, '%d/%m/%Y') AS nascimento
                FROM jogador j
                WHERE j.time_id = 1
                  AND j.data_nascimento = (SELECT MIN(data_nascimento)
                                           FROM jogador
                                           WHERE time_id = 1)
                """;
        return executar(sql, "jogador mais velho");
    }

    // [11]
    public List<String[]> timesQueNuncaEnfrentaram() {
        String sql = """
                SELECT t.nome AS time, t.cidade
                FROM time t
                WHERE t.id <> 1
                  AND t.id NOT IN (SELECT mandante_id  FROM partida WHERE visitante_id = 1
                                   UNION
                                   SELECT visitante_id FROM partida WHERE mandante_id  = 1)
                """;
        return executar(sql, "times que nunca enfrentaram o Cruzeiro");
    }

    // [12]
    public List<String[]> partidasAcimaDaMedia() {
        String sql = """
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
                ORDER BY total_gols DESC
                """;
        return executar(sql, "partidas acima da média");
    }

    // ============================== AUXILIAR ==============================

    /** Roda o SELECT e monta a tabela; as colunas variam de um relatório para outro. */
    private List<String[]> executar(String sql, String nome) {
        List<String[]> tabela = new ArrayList<>();
        try (Connection con = ConexaoMySQL.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int colunas = meta.getColumnCount();

            String[] cabecalho = new String[colunas];
            for (int i = 1; i <= colunas; i++) cabecalho[i - 1] = meta.getColumnLabel(i);
            tabela.add(cabecalho);

            while (rs.next()) {
                String[] linha = new String[colunas];
                for (int i = 1; i <= colunas; i++) {
                    String valor = rs.getString(i);
                    linha[i - 1] = valor == null ? "-" : valor;
                }
                tabela.add(linha);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erro no relatório " + nome, e);
        }
        return tabela;
    }
}
