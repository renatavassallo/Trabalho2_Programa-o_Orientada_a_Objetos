
package biblioteca.domain.repositorios;

import biblioteca.domain.modelo.Livro;
import java.util.List;
import java.util.Optional;

/**
 * Define o contrato de persistência e consulta dos livros
 * pertencentes ao acervo da biblioteca.
 */
public interface LivroRepository {

    /**
     * Armazena um novo livro no repositório.
     *
     * @param livro livro que será armazenado
     */
    void salvar(Livro livro);

    /**
     * Busca um livro utilizando seu código identificador.
     *
     * @param codigo código do livro
     * @return Optional contendo o livro encontrado ou vazio
     *         caso não exista registro correspondente
     */
    Optional<Livro> buscarPorCodigo(int codigo);

    /**
     * Recupera todos os livros cadastrados.
     *
     * @return lista de livros existentes
     */
    List<Livro> listarTodos();

    /**
     * Atualiza a disponibilidade de um livro.
     *
     * @param codigo código identificador do livro
     * @param disponivel novo estado de disponibilidade
     */
    void atualizarDisponibilidade(int codigo, boolean disponivel);
}
