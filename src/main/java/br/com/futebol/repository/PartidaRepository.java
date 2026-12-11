package br.com.futebol.repository;

import br.com.futebol.database.ConexaoMySQL;
import br.com.futebol.model.Partida;
import br.com.futebol.model.Time;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PartidaRepository implements Repository<Partida> {

    // A tabela time entra duas vezes: uma como mandante (m) e outra como visitante (v)
    private static final String SELECT_BASE =
            "SELECT p.*, m.nome AS mandante_nome, v.nome AS visitante_nome "
          + "FROM partida p "
          + "INNER JOIN time m ON m.id = p.mandante_id "
          + "INNER JOIN time v ON v.id = p.visitante_id ";

    @Override
    public void inserir(Partida partida) {
        String sql = "INSERT INTO partida (mandante_id, visitante_id, gols_mandante, gols_visitante, data_partida, competicao) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexaoMySQL.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            preencher(ps, partida);
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) partida.setId(chaves.getInt(1));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao inserir partida (os times existem e são diferentes?)", e);
        }
    }

    @Override
    public void alterar(Partida partida) {
        String sql = "UPDATE partida SET mandante_id = ?, visitante_id = ?, gols_mandante = ?, gols_visitante = ?, "
                   + "data_partida = ?, competicao = ? WHERE id = ?";
        try (Connection con = ConexaoMySQL.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, partida);
            ps.setInt(7, partida.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao alterar partida", e);
        }
    }

    @Override
    public void excluir(int id) {
        try (Connection con = ConexaoMySQL.getConexao();
             PreparedStatement ps = con.prepareStatement("DELETE FROM partida WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao excluir partida", e);
        }
    }

    @Override
    public Partida buscarPorId(int id) {
        try (Connection con = ConexaoMySQL.getConexao();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "WHERE p.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao buscar partida", e);
        }
    }

    @Override
    public List<Partida> listar() {
        List<Partida> partidas = new ArrayList<>();
        try (Connection con = ConexaoMySQL.getConexao();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "ORDER BY p.data_partida");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) partidas.add(mapear(rs));
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao listar partidas", e);
        }
        return partidas;
    }

    private void preencher(PreparedStatement ps, Partida partida) throws SQLException {
        ps.setInt(1, partida.getMandante().getId());
        ps.setInt(2, partida.getVisitante().getId());
        setIntegerOuNull(ps, 3, partida.getGolsMandante());
        setIntegerOuNull(ps, 4, partida.getGolsVisitante());
        ps.setObject(5, partida.getData());
        ps.setString(6, partida.getCompeticao());
    }

    private void setIntegerOuNull(PreparedStatement ps, int indice, Integer valor) throws SQLException {
        if (valor == null) ps.setNull(indice, Types.TINYINT);
        else ps.setInt(indice, valor);
    }

    private Partida mapear(ResultSet rs) throws SQLException {
        Time mandante = new Time(rs.getInt("mandante_id"));
        mandante.setNome(rs.getString("mandante_nome"));
        Time visitante = new Time(rs.getInt("visitante_id"));
        visitante.setNome(rs.getString("visitante_nome"));

        Partida partida = new Partida(mandante, visitante,
                rs.getObject("data_partida", LocalDate.class),
                rs.getString("competicao"));
        partida.setId(rs.getInt("id"));
        partida.setGolsMandante(rs.getObject("gols_mandante", Integer.class));
        partida.setGolsVisitante(rs.getObject("gols_visitante", Integer.class));
        return partida;
    }
}
