package br.edu.biblioteca.infrastructure.persistence.jdbc;

import br.edu.biblioteca.application.ports.TransacaoPort;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Supplier;

/** Controla commit e rollback das operacoes JDBC. */
public final class JdbcTransacao implements TransacaoPort {

    private final JdbcConnectionFactory conexoes;

    public JdbcTransacao(JdbcConnectionFactory conexoes) {
        this.conexoes = conexoes;
    }

    @Override
    public synchronized <T> T executar(Supplier<T> operacao) {

        if (conexoes.obterTransacao() != null) {
            return operacao.get();
        }

        try (Connection conn = conexoes.abrirFisica()) {

            conn.setAutoCommit(false);
            conexoes.vincular(conn);

            try {
                T resultado = operacao.get();
                conn.commit();
                return resultado;

            } catch (RuntimeException | Error | SQLException e) {

                try {
                    conn.rollback();
                } catch (SQLException falhaRollback) {
                    e.addSuppressed(falhaRollback);
                }

                throw e;

            } finally {
                conexoes.desvincular();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Falha na transacao do banco.", e);
        }
    }
}
