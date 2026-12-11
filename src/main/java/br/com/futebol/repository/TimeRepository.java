package br.com.futebol.repository;

import br.com.futebol.database.ConexaoMySQL;
import br.com.futebol.model.Time;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TimeRepository implements Repository<Time> {

    @Override
    public void inserir(Time time) {
        String sql = "INSERT INTO time (nome, apelido, cidade, estadio, data_fundacao) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexaoMySQL.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            preencher(ps, time);
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) time.setId(chaves.getInt(1));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao inserir time", e);
        }
    }

    @Override
    public void alterar(Time time) {
        String sql = "UPDATE time SET nome = ?, apelido = ?, cidade = ?, estadio = ?, data_fundacao = ? WHERE id = ?";
        try (Connection con = ConexaoMySQL.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, time);
            ps.setInt(6, time.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao alterar time", e);
        }
    }

    @Override
    public void excluir(int id) {
        try (Connection con = ConexaoMySQL.getConexao();
             PreparedStatement ps = con.prepareStatement("DELETE FROM time WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            // Falha de FK: o time ainda tem jogadores ou partidas
            throw new RepositoryException("Erro ao excluir time (verifique se ele tem jogadores ou partidas)", e);
        }
    }

    @Override
    public Time buscarPorId(int id) {
        try (Connection con = ConexaoMySQL.getConexao();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM time WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao buscar time", e);
        }
    }

    @Override
    public List<Time> listar() {
        List<Time> times = new ArrayList<>();
        try (Connection con = ConexaoMySQL.getConexao();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM time ORDER BY nome");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) times.add(mapear(rs));
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao listar times", e);
        }
        return times;
    }

    private void preencher(PreparedStatement ps, Time time) throws SQLException {
        ps.setString(1, time.getNome());
        ps.setString(2, time.getApelido());
        ps.setString(3, time.getCidade());
        ps.setString(4, time.getEstadio());
        ps.setObject(5, time.getDataFundacao());
    }

    private Time mapear(ResultSet rs) throws SQLException {
        Time time = new Time(
                rs.getString("nome"),
                rs.getString("apelido"),
                rs.getString("cidade"),
                rs.getString("estadio"),
                rs.getObject("data_fundacao", LocalDate.class));
        time.setId(rs.getInt("id"));
        return time;
    }
}
