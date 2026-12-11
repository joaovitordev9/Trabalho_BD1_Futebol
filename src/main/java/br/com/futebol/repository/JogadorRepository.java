package br.com.futebol.repository;

import br.com.futebol.database.ConexaoMySQL;
import br.com.futebol.model.Jogador;
import br.com.futebol.model.Posicao;
import br.com.futebol.model.Time;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JogadorRepository implements Repository<Jogador> {

    // JOIN para já trazer o nome do time junto com o jogador
    private static final String SELECT_BASE =
            "SELECT j.*, t.nome AS time_nome FROM jogador j INNER JOIN time t ON t.id = j.time_id ";

    @Override
    public void inserir(Jogador jogador) {
        String sql = "INSERT INTO jogador (nome, posicao, data_nascimento, nacionalidade, time_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexaoMySQL.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            preencher(ps, jogador);
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) jogador.setId(chaves.getInt(1));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao inserir jogador (o time existe?)", e);
        }
    }

    @Override
    public void alterar(Jogador jogador) {
        String sql = "UPDATE jogador SET nome = ?, posicao = ?, data_nascimento = ?, nacionalidade = ?, time_id = ? WHERE id = ?";
        try (Connection con = ConexaoMySQL.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, jogador);
            ps.setInt(6, jogador.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao alterar jogador", e);
        }
    }

    @Override
    public void excluir(int id) {
        try (Connection con = ConexaoMySQL.getConexao();
             PreparedStatement ps = con.prepareStatement("DELETE FROM jogador WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao excluir jogador", e);
        }
    }

    @Override
    public Jogador buscarPorId(int id) {
        try (Connection con = ConexaoMySQL.getConexao();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "WHERE j.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao buscar jogador", e);
        }
    }

    @Override
    public List<Jogador> listar() {
        List<Jogador> jogadores = new ArrayList<>();
        try (Connection con = ConexaoMySQL.getConexao();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "ORDER BY t.nome, j.nome");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) jogadores.add(mapear(rs));
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao listar jogadores", e);
        }
        return jogadores;
    }

    private void preencher(PreparedStatement ps, Jogador jogador) throws SQLException {
        ps.setString(1, jogador.getNome());
        ps.setString(2, jogador.getPosicao().name());
        ps.setObject(3, jogador.getDataNascimento());
        ps.setString(4, jogador.getNacionalidade());
        ps.setInt(5, jogador.getTime().getId());
    }

    private Jogador mapear(ResultSet rs) throws SQLException {
        Time time = new Time(rs.getInt("time_id"));
        time.setNome(rs.getString("time_nome"));

        Jogador jogador = new Jogador(
                rs.getString("nome"),
                Posicao.valueOf(rs.getString("posicao")),
                rs.getObject("data_nascimento", LocalDate.class),
                rs.getString("nacionalidade"),
                time);
        jogador.setId(rs.getInt("id"));
        return jogador;
    }
}
