
package biblioteca.infrastructure.persistence.mappers;

import biblioteca.domain.modelo.Administrador;
import biblioteca.domain.modelo.Aluno;
import biblioteca.domain.modelo.Pessoa;
import biblioteca.domain.modelo.Professor;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Responsável por converter registros do banco de dados
 * em objetos do domínio da biblioteca.
 *
 * <p>Reconstrói usuários conforme o perfil armazenado,
 * permitindo a criação de objetos Aluno, Professor
 * ou Administrador.</p>
 *
 * <p>Preserva o hash BCrypt da senha armazenada no banco,
 * evitando que a senha seja criptografada novamente
 * durante a reconstrução do usuário.</p>
 */
public class UsuarioMapper {

    /**
     * Construtor padrão do mapeador de usuários.
     */
    public UsuarioMapper() {
    }

    /**
     * Reconstrói um usuário a partir de um registro JDBC.
     *
     * <p>Recupera a matrícula, o nome, o hash da senha,
     * o tipo de usuário e o valor acumulado de multas.</p>
     *
     * <p>Instancia a classe correspondente ao perfil
     * armazenado no banco de dados.</p>
     *
     * <p>Preserva o hash BCrypt original, evitando
     * a aplicação de um novo processo de hash.</p>
     *
     * @param rs resultado JDBC posicionado no registro
     *           do usuário que será reconstruído
     * @return usuário reconstruído com seus dados
     *         e hash de senha original
     * @throws SQLException se ocorrer uma falha
     *                      durante a leitura dos dados
     */
    public static Pessoa fromResultSet(ResultSet rs)
            throws SQLException {

        String matricula = rs.getString("matricula");
        String nome = rs.getString("nome");
        String senhaHash = rs.getString("senha");
        String tipo = rs.getString("tipo");
        double multa = rs.getDouble("multa_acumulada");

        Pessoa pessoa;

        if ("PROFESSOR".equalsIgnoreCase(tipo)) {
            pessoa = new Professor(
                    matricula, nome, senhaHash, true
            );

        } else if ("ADMINISTRADOR".equalsIgnoreCase(tipo)) {
            pessoa = new Administrador(
                    matricula, nome, senhaHash, true
            );

        } else {
            pessoa = new Aluno(
                    matricula, nome, senhaHash, true
            );
        }

        if (multa > 0) {
            pessoa.adicionarMulta(multa);
        }

        return pessoa;
    }
}
