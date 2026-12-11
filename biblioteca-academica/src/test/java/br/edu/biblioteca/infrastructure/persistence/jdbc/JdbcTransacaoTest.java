package br.edu.biblioteca.infrastructure.persistence.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JdbcTransacaoTest {

    private JdbcConnectionFactory conexoes;
    private JdbcTransacao transacao;

    @BeforeEach
    void prepararBanco() throws SQLException {
        conexoes = new JdbcConnectionFactory(
            "jdbc:h2:mem:" + UUID.randomUUID()
                + ";DB_CLOSE_DELAY=-1",
            "sa", ""
        );

        transacao = new JdbcTransacao(conexoes);

        try (Connection conn = conexoes.abrir();
             var stmt = conn.createStatement()) {

            stmt.execute(
                "CREATE TABLE registros (id INT PRIMARY KEY)"
            );
        }
    }

    private void inserir(int id) {
        try (Connection conn = conexoes.abrir();
             var stmt = conn.prepareStatement(
                 "INSERT INTO registros VALUES (?)")) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    private int contar() throws SQLException {
        try (Connection conn = conexoes.abrir();
             var stmt = conn.createStatement();
             var rs = stmt.executeQuery(
                 "SELECT COUNT(*) FROM registros")) {

            rs.next();
            return rs.getInt(1);
        }
    }

    @Test
    void confirmaOperacoesComCommit() throws SQLException {
        transacao.executar(() -> {
            inserir(1);
            inserir(2);
            return null;
        });

        assertEquals(2, contar());
    }

    @Test
    void desfazOperacoesQuandoOcorreErro()
            throws SQLException {

        assertThrows(IllegalStateException.class, () ->
            transacao.executar(() -> {
                inserir(1);
                inserir(2);
                throw new IllegalStateException("Falha simulada");
            })
        );

        assertEquals(0, contar());
    }

    @Test
    void desfazOperacoesQuandoBancoRejeitaInsercao()
            throws SQLException {

        assertThrows(IllegalStateException.class, () ->
            transacao.executar(() -> {
                inserir(1);
                inserir(1);
                return null;
            })
        );

        assertEquals(0, contar());
    }

    @Test
    void permiteNovaTransacaoDepoisDeRollback()
            throws SQLException {

        assertThrows(IllegalStateException.class, () ->
            transacao.executar(() -> {
                inserir(1);
                throw new IllegalStateException("Falha simulada");
            })
        );

        transacao.executar(() -> {
            inserir(2);
            return null;
        });

        assertEquals(1, contar());
    }
}