package br.edu.biblioteca.domain.entities;

import br.edu.biblioteca.domain.exceptions.RegraNegocioException;
import br.edu.biblioteca.domain.exceptions.LivroIndisponivelException;

/** Representa um livro do acervo da biblioteca. */
public class Livro {

    private final int codigo;
    private final String titulo;
    private final String autor;
    private boolean disponivel;

    /**
     * Cria um livro inicialmente disponível.
     * @param codigo código positivo
     * @param titulo título do livro
     * @param autor autor do livro
     */
    public Livro(int codigo, String titulo, String autor) {
        this(codigo, titulo, autor, true);
    }

    /**
     * Cria um livro com disponibilidade informada.
     * @param codigo código positivo
     * @param titulo título do livro
     * @param autor autor do livro
     * @param disponivel disponibilidade inicial
     * @throws RegraNegocioException se os dados forem inválidos
     */
    public Livro(int codigo, String titulo, String autor,
                 boolean disponivel) {

        if (codigo <= 0) {
            throw new RegraNegocioException("Codigo invalido.");
        }

        if (titulo == null || titulo.isBlank()) {
            throw new RegraNegocioException("Titulo obrigatorio.");
        }

        if (autor == null || autor.isBlank()) {
            throw new RegraNegocioException("Autor obrigatorio.");
        }

        this.codigo = codigo;
        this.titulo = titulo;
        this.autor = autor;
        this.disponivel = disponivel;
    }

    /**
     * Consulta o código do livro.
     * @return o código do livro
     */
    public int getCodigo() {
        return codigo;
    }


    /**
     * Consulta o título do livro.
     * @return o título do livro
     */
    public String getTitulo() {
        return titulo;
    }

    /**
     * Consulta o autor do livro.
     * @return o autor do livro
     */
    public String getAutor() {
        return autor;
    }

    /**
     * Consulta a disponibilidade do livro.
     * @return a disponibilidade do livro
     */
    public boolean isDisponivel() {
        return disponivel;
    }

    /**
     * Marca o livro como indisponível.
     * @throws LivroIndisponivelException se já estiver indisponível
     */
    public void emprestar() {
        if (!disponivel) {
            throw new LivroIndisponivelException(
                "Livro indisponivel."
            );
        }

        disponivel = false;
    }

    /**
     * Restabelece a disponibilidade do livro.
     * @throws RegraNegocioException se já estiver disponível
     */
    public void devolver() {
        if (disponivel) {
            throw new RegraNegocioException(
                "O livro ja esta disponivel."
            );
        }

        disponivel = true;
    }
}
