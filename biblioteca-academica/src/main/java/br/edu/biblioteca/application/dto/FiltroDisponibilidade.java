package br.edu.biblioteca.application.dto;

/**
 * Filtro de situação aplicado na busca de livros.
 */
public enum FiltroDisponibilidade {

    /** Não filtra: aceita qualquer livro. */
    TODOS {
        @Override
        public boolean aceita(boolean disponivel) {
            return true;
        }
    },

    /** Aceita somente livros disponíveis. */
    DISPONIVEIS {
        @Override
        public boolean aceita(boolean disponivel) {
            return disponivel;
        }
    },

    /** Aceita somente livros emprestados. */
    EMPRESTADOS {
        @Override
        public boolean aceita(boolean disponivel) {
            return !disponivel;
        }
    };

    /**
     * Verifica se um livro com a disponibilidade informada passa pelo filtro.
     *
     * @param disponivel disponibilidade do livro avaliado
     * @return {@code true} se o livro deve aparecer no resultado
     */
    public abstract boolean aceita(boolean disponivel);
}
