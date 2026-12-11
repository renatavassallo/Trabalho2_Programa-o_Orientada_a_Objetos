
package biblioteca.infrastructure.persistence.mappers;

import biblioteca.domain.modelo.Livro;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Responsável por converter registros do banco de dados
 * em objetos do tipo {@link Livro}.
 *
 * <p>Realiza o mapeamento dos campos retornados pelas consultas
 * JDBC para os atributos correspondentes da entidade Livro.</p>
 *
 * <p>Essa classe auxilia na separação entre a camada
 * de persistência e o modelo de domínio da biblioteca.</p>
 */
public class LivroMapper {

    /**
     * Construtor padrão do mapeador de livros.
     */
    public LivroMapper() {
    }

    /**
     * Converte o registro atual de um ResultSet em um objeto Livro.
     *
     * <p>Recupera o código, o título, o autor e a disponibilidade
     * do livro a partir das colunas retornadas pelo banco.</p>
     *
     * <p>O objeto criado recebe os dados do registro,
     * incluindo seu estado de disponibilidade.</p>
     *
     * @param rs resultado JDBC posicionado no registro
     *           que será convertido
     * @return objeto Livro preenchido com os dados
     *         recuperados do banco
     * @throws SQLException se ocorrer uma falha ao acessar
     *                      os dados do ResultSet
     */
    public static Livro fromResultSet(ResultSet rs)
            throws SQLException {

        Livro livro = new Livro(
                rs.getInt("codigo"),
                rs.getString("titulo"),
                rs.getString("autor")
        );

        livro.setDisponivel(rs.getBoolean("disponivel"));

        return livro;
    }
}
