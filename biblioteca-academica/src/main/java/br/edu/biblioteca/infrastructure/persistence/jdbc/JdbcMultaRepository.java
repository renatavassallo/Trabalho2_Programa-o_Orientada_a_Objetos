package br.edu.biblioteca.infrastructure.persistence.jdbc;

import br.edu.biblioteca.application.ports.MultaRepository;
import br.edu.biblioteca.domain.entities.Multa;
import br.edu.biblioteca.domain.entities.Emprestimo;

import java.math.BigDecimal;
import java.sql.*;
import java.time.temporal.ChronoUnit;

/**
 * Gerencia a persistência das multas utilizando JDBC.
 */
public class JdbcMultaRepository implements MultaRepository {

    private final JdbcConnectionFactory conexoes;

    /**
     * Cria o repositório de multas.
     *
     * @param conexoes fábrica de conexões com o banco de dados
     */
    public JdbcMultaRepository(JdbcConnectionFactory conexoes) {
        this.conexoes = conexoes;
    }

    /**
     * Registra uma multa no banco de dados.
     *
     * @param multa multa a ser registrada
     */
    @Override
    public void salvar(Multa multa) {

        Emprestimo emprestimo = multa.getEmprestimo();

        long dias = emprestimo.diasDeAtraso();

        if (emprestimo.getDataPrevistaDevolucao() != null
                && emprestimo.getDataDevolucao() != null) {

            dias = Math.max(0, ChronoUnit.DAYS.between(
                emprestimo.getDataPrevistaDevolucao(),
                emprestimo.getDataDevolucao()
            ));
        }

        String sql = """
            INSERT INTO multas
            (emprestimo_id, usuario_matricula,
             dias_atraso, valor, paga)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conn = conexoes.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, emprestimo.getId());
            stmt.setString(2, emprestimo.getUsuario().getMatricula());
            stmt.setInt(3, Math.toIntExact(dias));
            stmt.setBigDecimal(4, multa.getValor());
            stmt.setBoolean(5, multa.isPaga());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Falha ao salvar multa.", e);
        }
    }

    /**
     * Verifica se o usuário possui multas pendentes.
     *
     * @param matricula matrícula do usuário
     * @return verdadeiro se houver multas não pagas
     */
    @Override
    public boolean existePendentePorUsuario(String matricula) {

        String sql = """
            SELECT COUNT(*) FROM multas
            WHERE usuario_matricula = ? AND paga = FALSE
            """;

        try (Connection conn = conexoes.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, matricula);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Falha ao consultar multas.", e);
        }
    }

    /**
     * Consulta o valor total das multas pendentes do usuário.
     *
     * @param matricula matrícula do usuário
     * @return valor total das multas não pagas
     */
    @Override
    public BigDecimal consultarTotalPendente(String matricula) {

        String sql = """
            SELECT COALESCE(SUM(valor), 0)
            FROM multas
            WHERE usuario_matricula = ? AND paga = FALSE
            """;

        try (Connection conn = conexoes.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, matricula);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next()
                    ? rs.getBigDecimal(1)
                    : BigDecimal.ZERO;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Falha ao consultar saldo de multas.", e);
        }
    }

    /**
     * Registra a quitação das multas pendentes do usuário,
     * preservando o histórico no banco de dados.
     *
     * @param matricula matrícula do usuário
     * @return quantidade de multas quitadas
     */
    @Override
    public int quitarPendentes(String matricula) {

        String sql = """
            UPDATE multas
            SET paga = TRUE
            WHERE usuario_matricula = ? AND paga = FALSE
            """;

        try (Connection conn = conexoes.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, matricula);

            return stmt.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Falha ao quitar multas.", e);
        }
    }
}