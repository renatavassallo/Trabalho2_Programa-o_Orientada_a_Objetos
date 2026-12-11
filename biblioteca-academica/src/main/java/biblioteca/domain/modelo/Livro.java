
package biblioteca.domain.modelo;

/**
 * Representa um livro pertencente ao acervo da biblioteca.
 *
 * Armazena as informações de identificação, título, autor
 * e disponibilidade para empréstimos.
 */
public class Livro {

    private int codigo;
    private String titulo;
    private String autor;
    private boolean disponivel;

    /**
     * Cria um livro inicialmente disponível para empréstimo.
     *
     * @param codigo código identificador do livro
     * @param titulo título da obra
     * @param autor autor da obra
     */
    public Livro(int codigo, String titulo, String autor) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.autor = autor;
        this.disponivel = true;
    }

    /**
     * Retorna o código identificador do livro.
     *
     * @return código do livro
     */
    public int getCodigo() {
        return codigo;
    }

    /**
     * Retorna o título do livro.
     *
     * @return título da obra
     */
    public String getTitulo() {
        return titulo;
    }

    /**
     * Retorna o nome do autor do livro.
     *
     * @return autor da obra
     */
    public String getAutor() {
        return autor;
    }

    /**
     * Verifica se o livro está disponível para empréstimo.
     *
     * @return true se estiver disponível; false caso contrário
     */
    public boolean isDisponivel() {
        return disponivel;
    }

    /**
     * Marca o livro como emprestado.
     */
    public void emprestar() {
        this.disponivel = false;
    }

    /**
     * Marca o livro como disponível após a devolução.
     */
    public void devolver() {
        this.disponivel = true;
    }

    /**
     * Atualiza a disponibilidade do livro.
     *
     * @param disponivel novo estado de disponibilidade
     */
    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }
}
