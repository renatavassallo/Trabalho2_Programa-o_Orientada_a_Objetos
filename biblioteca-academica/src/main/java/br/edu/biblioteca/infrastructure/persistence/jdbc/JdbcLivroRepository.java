package br.edu.biblioteca.infrastructure.persistence.jdbc;

import br.edu.biblioteca.application.ports.LivroRepository;
import br.edu.biblioteca.domain.entities.Livro;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementa a persistencia de livros utilizando JDBC. */
public class JdbcLivroRepository implements LivroRepository {

    private final JdbcConnectionFactory conexoes;

    public JdbcLivroRepository(JdbcConnectionFactory conexoes) {
        this.conexoes = conexoes;
    }

    @Override
    public void salvar(Livro livro) {
        String sql = """
            INSERT INTO livros
            (codigo, titulo, autor, disponivel)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conn = conexoes.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, livro.getCodigo());
            stmt.setString(2, livro.getTitulo());
            stmt.setString(3, livro.getAutor());
            stmt.setBoolean(4, livro.isDisponivel());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Falha ao cadastrar livro.", e);
        }
    }

    @Override
    public void atualizar(Livro livro) {
        String sql = """
            UPDATE livros
            SET titulo = ?, autor = ?, disponivel = ?
            WHERE codigo = ?
            """;

        try (Connection conn = conexoes.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, livro.getTitulo());
            stmt.setString(2, livro.getAutor());
            stmt.setBoolean(3, livro.isDisponivel());
            stmt.setInt(4, livro.getCodigo());

            if (stmt.executeUpdate() != 1) {
                throw new IllegalStateException(
                    "Livro nao encontrado.");
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Falha ao atualizar livro.", e);
        }
    }

    @Override
    public Optional<Livro> buscarPorCodigo(int codigo) {
        String sql = "SELECT * FROM livros WHERE codigo = ?";

        try (Connection conn = conexoes.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, codigo);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next()
                    ? Optional.of(mapear(rs))
                    : Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Falha ao buscar livro.", e);
        }
    }

    @Override
    public List<Livro> listarTodos() {
        return consultar(
            "SELECT * FROM livros ORDER BY titulo", null);
    }

    @Override
    public List<Livro> buscarPorTitulo(String trecho) {
        return consultar(
            "SELECT * FROM livros WHERE LOWER(titulo) LIKE LOWER(?) ORDER BY titulo",
            "%" + trecho + "%");
    }

    @Override
    public boolean existePorCodigo(int codigo) {
        return buscarPorCodigo(codigo).isPresent();
    }

    private List<Livro> consultar(String sql, String parametro) {
        List<Livro> livros = new ArrayList<>();

        try (Connection conn = conexoes.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (parametro != null) {
                stmt.setString(1, parametro);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    livros.add(mapear(rs));
                }
            }

            return livros;

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Falha ao consultar livros.", e);
        }
    }

    private Livro mapear(ResultSet rs) throws SQLException {
        return new Livro(
            rs.getInt("codigo"),
            rs.getString("titulo"),
            rs.getString("autor"),
            rs.getBoolean("disponivel")
        );
    }
}
