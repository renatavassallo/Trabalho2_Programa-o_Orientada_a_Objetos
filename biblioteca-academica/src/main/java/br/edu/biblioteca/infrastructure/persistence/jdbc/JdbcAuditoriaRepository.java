package br.edu.biblioteca.infrastructure.persistence.jdbc;

import br.edu.biblioteca.application.ports.AuditoriaPort;
import java.sql.*;

/** Registra eventos de auditoria no banco de dados. */
public class JdbcAuditoriaRepository implements AuditoriaPort {

    private final JdbcConnectionFactory conexoes;

    public JdbcAuditoriaRepository(JdbcConnectionFactory conexoes) {
        this.conexoes = conexoes;
    }

    @Override
    public void registrar(String matriculaAutor,
                          String acao,
                          String detalhe) {

        String sql = """
            INSERT INTO auditoria
            (usuario_matricula, acao, detalhes)
            VALUES (?, ?, ?)
            """;

        try (Connection conn = conexoes.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, matriculaAutor);
            stmt.setString(2, acao);
            stmt.setString(3, detalhe);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Falha ao registrar auditoria.", e);
        }
    }
}
