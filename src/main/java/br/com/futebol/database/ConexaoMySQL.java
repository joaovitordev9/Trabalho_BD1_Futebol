package br.com.futebol.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Abre conexões com o MySQL. Ajuste usuário e senha para o seu ambiente. */
public final class ConexaoMySQL {

    private static final String URL = "jdbc:mysql://localhost:3306/cruzeiro_db";
    private static final String USUARIO = "root";
    private static final String SENHA = "sua_senha";  // troque pela senha do seu MySQL

    private ConexaoMySQL() {
    }

    public static Connection getConexao() throws SQLException {
        Connection conexao = DriverManager.getConnection(URL, USUARIO, SENHA);
        try (Statement st = conexao.createStatement()) {
            st.execute("SET lc_time_names = 'pt_BR'"); // DAYNAME/MONTHNAME em português
        }
        return conexao;
    }
}
