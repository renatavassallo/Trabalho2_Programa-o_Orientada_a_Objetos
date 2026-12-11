package br.edu.biblioteca.infrastructure.persistence.jdbc;

import br.edu.biblioteca.application.ports.*;
import br.edu.biblioteca.domain.entities.*;
import br.edu.biblioteca.domain.enums.StatusEmprestimo;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Gerencia a persistencia dos emprestimos utilizando JDBC. */
public class JdbcEmprestimoRepository implements EmprestimoRepository {

    private final JdbcConnectionFactory conexoes;
    private final UsuarioRepository usuarios;
    private final LivroRepository livros;

    public JdbcEmprestimoRepository(
            JdbcConnectionFactory conexoes,
            UsuarioRepository usuarios,
            LivroRepository livros) {

        this.conexoes = conexoes;
        this.usuarios = usuarios;
        this.livros = livros;
    }

    @Override
    public void salvar(Emprestimo emprestimo) {
        String sql = """
            INSERT INTO emprestimos
            (usuario_matricula, livro_codigo, status,
             data_solicitacao, data_prevista_devolucao,
             data_devolucao)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = conexoes.abrir();
             PreparedStatement stmt = conn.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, emprestimo.getUsuario().getMatricula());
            stmt.setInt(2, emprestimo.getLivro().getCodigo());
            stmt.setString(3, emprestimo.getStatus().name());
            stmt.setObject(4, emprestimo.getDataSolicitacao());
            stmt.setObject(5, emprestimo.getDataPrevistaDevolucao());
            stmt.setObject(6, emprestimo.getDataDevolucao());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (!rs.next()) {
                    throw new IllegalStateException(
                        "Identificador nao gerado.");
                }

                emprestimo.atribuirId(rs.getInt(1));
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Falha ao salvar emprestimo.", e);
        }
    }

    @Override
    public void atualizar(Emprestimo emprestimo) {
        String sql = """
            UPDATE emprestimos
            SET status = ?,
                data_prevista_devolucao = ?,
                data_devolucao = ?
            WHERE id = ?
            """;

        try (Connection conn = conexoes.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, emprestimo.getStatus().name());
            stmt.setObject(2, emprestimo.getDataPrevistaDevolucao());
            stmt.setObject(3, emprestimo.getDataDevolucao());
            stmt.setInt(4, emprestimo.getId());

            if (stmt.executeUpdate() != 1) {
                throw new IllegalStateException(
                    "Emprestimo nao encontrado.");
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Falha ao atualizar emprestimo.", e);
        }
    }

    @Override
    public Optional<Emprestimo> buscarPorId(int id) {
        return consultar(
            "SELECT * FROM emprestimos WHERE id = ?", id
        ).stream().findFirst();
    }

    @Override
    public List<Emprestimo> listarPorUsuario(String matricula) {
        return consultar(
            "SELECT * FROM emprestimos WHERE usuario_matricula = ? ORDER BY id DESC",
            matricula
        );
    }

    @Override
    public List<Emprestimo> listarPorStatus(StatusEmprestimo status) {
        return consultar(
            "SELECT * FROM emprestimos WHERE status = ? ORDER BY id",
            status.name()
        );
    }

    private List<Emprestimo> consultar(String sql, Object parametro) {
        List<Emprestimo> resultado = new ArrayList<>();

        try (Connection conn = conexoes.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, parametro);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    resultado.add(mapear(rs));
                }
            }

            return resultado;

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Falha ao consultar emprestimos.", e);
        }
    }

    private Emprestimo mapear(ResultSet rs) throws SQLException {

        Pessoa usuario = usuarios.buscarPorMatricula(
            rs.getString("usuario_matricula")
        ).orElseThrow(() -> new IllegalStateException(
            "Usuario do emprestimo nao encontrado."));

        Livro livro = livros.buscarPorCodigo(
            rs.getInt("livro_codigo")
        ).orElseThrow(() -> new IllegalStateException(
            "Livro do emprestimo nao encontrado."));

        return new Emprestimo(
            rs.getInt("id"),
            usuario,
            livro,
            StatusEmprestimo.valueOf(rs.getString("status")),
            lerData(rs, "data_solicitacao"),
            lerData(rs, "data_prevista_devolucao"),
            lerData(rs, "data_devolucao")
        );
    }

    private LocalDate lerData(ResultSet rs, String coluna)
            throws SQLException {

        java.sql.Date data = rs.getDate(coluna);
        return data == null ? null : data.toLocalDate();
    }
}
