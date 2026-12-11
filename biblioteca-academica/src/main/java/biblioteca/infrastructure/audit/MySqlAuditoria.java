
package biblioteca.infrastructure.audit;

import biblioteca.infrastructure.persistence.connection.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Responsável pelo registro de eventos de auditoria no banco
 * de dados da biblioteca.
 *
 * <p>Armazena informações sobre as operações realizadas,
 * identificando o usuário responsável, a ação executada
 * e os detalhes correspondentes.</p>
 *
 * <p>Utiliza JDBC e PreparedStatement para executar
 * as operações de persistência com segurança.</p>
 */
public class MySqlAuditoria {

    /**
     * Registra um evento de auditoria no banco de dados.
     *
     * @param usuarioMatricula matrícula do usuário responsável
     *                         pela operação
     * @param acao identificação da ação executada
     * @param detalhes descrição complementar do evento
     * @throws RuntimeException caso ocorra uma falha
     *                          durante a gravação do registro
     */
    public void registrar(
            String usuarioMatricula,
            String acao,
            String detalhes) {

        String sql = "INSERT INTO auditoria (usuario_matricula, acao, detalhes) VALUES (?, ?, ?)";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, usuarioMatricula);
            stmt.setString(2, acao);
            stmt.setString(3, detalhes);

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erro ao registrar auditoria no banco: "
                            + e.getMessage(), e);
        }
    }
}
