package br.edu.biblioteca.application.ports;

import br.edu.biblioteca.domain.entities.Livro;
import java.util.List;
import java.util.Optional;

/** Contrato de persistencia de livros. */
public interface LivroRepository {

    /**
     * Persiste um novo registro de livro.
     * @param livro entidade a persistir
     */
    void salvar(Livro livro);

    /**
     * Atualiza um registro existente.
     * @param livro entidade com os dados atualizados
     */
    void atualizar(Livro livro);

    /**
     * Busca um registro pelo identificador.
     * @param codigo identificador consultado
     * @return entidade encontrada ou Optional vazio
     */
    Optional<Livro> buscarPorCodigo(int codigo);

    /**
     * Lista o acervo.
     * @return livros cadastrados
     */
    List<Livro> listarTodos();

    /**
     * Busca livros por trecho do título.
     * @param trecho texto pesquisado
     * @return livros correspondentes
     */
    List<Livro> buscarPorTitulo(String trecho);

    /**
     * Verifica se existe um registro com o identificador informado.
     * @param codigo identificador consultado
     * @return true se existir
     */
    boolean existePorCodigo(int codigo);
}
