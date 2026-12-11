package br.edu.biblioteca.application.usecases.livro;

import br.edu.biblioteca.application.dto.FiltroDisponibilidade;
import br.edu.biblioteca.application.dto.LivroResponse;
import br.edu.biblioteca.application.ports.LivroRepository;
import br.edu.biblioteca.domain.entities.Livro;

import java.util.List;

/**
 * Caso de uso: pesquisar livros por título e situação.
 */
public class BuscarLivro {

    private final LivroRepository livros;

    /**
     * Cria o caso de uso com os repositórios e serviços de que depende.
     *
     * @param livros repositório de livros
     */
    public BuscarLivro(LivroRepository livros) {
        this.livros = livros;
    }

    /**
     * Pesquisa livros no acervo.
     *
     * @param titulo trecho do título; vazio ou nulo para não filtrar por título
     * @param filtro situação desejada; nulo equivale a {@link FiltroDisponibilidade#TODOS}
     * @return livros que atendem aos critérios
     */
    public List<LivroResponse> executar(String titulo, FiltroDisponibilidade filtro) {
        FiltroDisponibilidade filtroEfetivo = filtro == null ? FiltroDisponibilidade.TODOS : filtro;
        List<Livro> candidatos = titulo == null || titulo.isBlank()
                ? livros.listarTodos()
                : livros.buscarPorTitulo(titulo.trim());

        return candidatos.stream()
                .filter(livro -> filtroEfetivo.aceita(livro.isDisponivel()))
                .map(LivroResponse::de)
                .toList();
    }
}
