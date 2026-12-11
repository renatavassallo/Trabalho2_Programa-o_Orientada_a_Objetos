package br.edu.biblioteca.infrastructure.persistence.jdbc;

import br.edu.biblioteca.application.ports.UsuarioRepository;
import br.edu.biblioteca.domain.entities.*;
import br.edu.biblioteca.domain.enums.TipoUsuario;

import java.sql.*;
import java.util.Optional;

/** Implementa a persistencia de usuarios utilizando JDBC. */
public class JdbcUsuarioRepository implements UsuarioRepository {

    private final JdbcConnectionFactory conexoes;

    public JdbcUsuarioRepository(JdbcConnectionFactory conexoes) {
        this.conexoes = conexoes;
    }

    @Override
    public void salvar(Pessoa usuario) {
        String sql = """
            INSERT INTO usuarios (matricula, nome, senha, tipo)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conn = conexoes.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, usuario.getMatricula());
            stmt.setString(2, usuario.getNome());
            stmt.setString(3, usuario.getSenhaHash());
            stmt.setString(4, usuario.getTipo().name());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Falha ao salvar usuario.", e);
        }
    }

    @Override
    public Optional<Pessoa> buscarPorMatricula(String matricula) {
        String sql = """
            SELECT matricula, nome, senha, tipo
            FROM usuarios WHERE matricula = ?
            """;

        try (Connection conn = conexoes.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, matricula);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next()
                    ? Optional.of(mapear(rs))
                    : Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Falha ao buscar usuario.", e);
        }
    }

    @Override
    public boolean existePorMatricula(String matricula) {
        return buscarPorMatricula(matricula).isPresent();
    }

    private Pessoa mapear(ResultSet rs) throws SQLException {
        String matricula = rs.getString("matricula");
        String nome = rs.getString("nome");
        String hash = rs.getString("senha");

        TipoUsuario tipo =
            TipoUsuario.valueOf(rs.getString("tipo"));

        return switch (tipo) {
            case ALUNO -> new Aluno(matricula, nome, hash);
            case PROFESSOR -> new Professor(matricula, nome, hash);
            case ADMINISTRADOR ->
                new Administrador(matricula, nome, hash);
        };
    }
}
