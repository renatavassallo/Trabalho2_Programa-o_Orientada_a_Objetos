
package biblioteca.domain.repositorios;

import biblioteca.domain.modelo.Pessoa;
import java.util.List;
import java.util.Optional;

/**
 * Define as operações de persistência e consulta dos usuários
 * cadastrados no sistema da biblioteca.
 *
 * Permite trabalhar com diferentes tipos de usuários
 * por meio da abstração Pessoa.
 */
public interface UsuarioRepository {

    /**
     * Armazena um novo usuário no repositório.
     *
     * @param usuario usuário que será armazenado
     */
    void salvar(Pessoa usuario);

    /**
     * Busca um usuário pela sua matrícula.
     *
     * @param matricula matrícula identificadora do usuário
     * @return Optional contendo o usuário encontrado ou vazio
     *         caso não exista registro correspondente
     */
    Optional<Pessoa> buscarPorMatricula(String matricula);

    /**
     * Recupera todos os usuários cadastrados.
     *
     * @return lista de usuários existentes
     */
    List<Pessoa> listarTodos();

    /**
     * Atualiza o valor de multa acumulada de um usuário.
     *
     * @param matricula matrícula do usuário
     * @param novaMulta novo valor da multa acumulada
     */
    void atualizarMulta(String matricula, double novaMulta);
}
