package br.edu.biblioteca.application.usecases.livro;

import br.edu.biblioteca.application.dto.LivroResponse;
import br.edu.biblioteca.application.ports.LivroRepository;

import java.util.List;

/**
 * Caso de uso: listar todo o acervo.
 */
public class ListarLivros {

    private final LivroRepository livros;

    /**
     * Cria o caso de uso com os repositórios e serviços de que depende.
     *
     * @param livros repositório de livros
     */
    public ListarLivros(LivroRepository livros) {
        this.livros = livros;
    }

    /**
     * Lista todos os livros cadastrados.
     *
     * @return livros do acervo, vazia se não houver nenhum
     */
    public List<LivroResponse> executar() {
        return livros.listarTodos().stream().map(LivroResponse::de).toList();
    }
}
