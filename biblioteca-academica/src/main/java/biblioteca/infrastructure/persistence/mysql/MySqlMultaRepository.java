
package biblioteca.infrastructure.persistence.mysql;

import biblioteca.domain.repositorios.MultaRepository;
import biblioteca.infrastructure.persistence.connection.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Implementação MySQL do repositório de multas.
 *
 * <p>Responsável por executar operações relacionadas à quitação
 * das multas pendentes dos usuários da biblioteca.</p>
 *
 * <p>Utiliza JDBC e transações para garantir que a atualização
 * das multas, do saldo acumulado e da auditoria seja realizada
 * de maneira consistente.</p>
 */
public class MySqlMultaRepository implements MultaRepository {

    /**
     * Registra a quitação das multas pendentes de um usuário.
     *
     * <p>A operação marca as multas como pagas, zera o valor
     * acumulado no cadastro do usuário e registra a ação
     * realizada pelo administrador na tabela de auditoria.</p>
     *
     * <p>Todas as alterações são executadas na mesma transação.
     * Em caso de falha, as alterações são revertidas.</p>
     *
     * @param matriculaUsuario matrícula do usuário cujas multas
     *                         serão quitadas
     * @param matriculaAdmin matrícula do administrador responsável
     *                       pela operação
     * @throws RuntimeException caso ocorra uma falha durante
     *                          a execução da transação
     */
    @Override
    public void quitarMultasUsuario(
            String matriculaUsuario,
            String matriculaAdmin) {

        String sqlMultas = "UPDATE multas SET paga = TRUE WHERE usuario_matricula = ? AND paga = FALSE";
        String sqlUser = "UPDATE usuarios SET multa_acumulada = 0.0 WHERE matricula = ?";
        String sqlAudit = "INSERT INTO auditoria (usuario_matricula, acao, detalhes) VALUES (?, 'QUITAR_MULTAS', ?)";

        Connection conn = null;

        try {
            conn = ConnectionFactory.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(sqlMultas)) {
                stmt.setString(1, matriculaUsuario);
                stmt.executeUpdate();
            }

            try (PreparedStatement stmt = conn.prepareStatement(sqlUser)) {
                stmt.setString(1, matriculaUsuario);
                stmt.executeUpdate();
            }

            try (PreparedStatement stmt = conn.prepareStatement(sqlAudit)) {
                stmt.setString(1, matriculaAdmin);
                stmt.setString(
                        2,
                        "Multas quitadas para a matrícula " + matriculaUsuario
                );
                stmt.executeUpdate();
            }

            conn.commit();

        } catch (SQLException e) {

            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }

            throw new RuntimeException(
                    "Erro transacional ao quitar multas.", e
            );

        } finally {

            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }
}
