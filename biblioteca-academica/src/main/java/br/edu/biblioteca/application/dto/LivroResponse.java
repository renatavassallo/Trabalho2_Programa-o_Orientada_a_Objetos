package br.edu.biblioteca.application.dto;

import br.edu.biblioteca.domain.entities.Livro;

/**
 * Representação de um livro para exibição.
 *
 * @param codigo     código do livro
 * @param titulo     título
 * @param autor      autor
 * @param disponivel {@code true} quando o livro pode ser emprestado
 */
public record LivroResponse(int codigo, String titulo, String autor, boolean disponivel) {

    /**
     * Converte uma entidade em sua representação de saída.
     *
     * @param livro entidade de origem
     * @return resposta equivalente
     */
    public static LivroResponse de(Livro livro) {
        return new LivroResponse(livro.getCodigo(), livro.getTitulo(), livro.getAutor(), livro.isDisponivel());
    }
}
