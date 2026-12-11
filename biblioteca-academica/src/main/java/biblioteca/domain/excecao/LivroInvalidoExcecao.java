
package biblioteca.domain.excecao;

/**
 * Exceção utilizada para indicar situações em que
 * um livro apresenta dados inválidos ou não atende
 * às condições necessárias para uma operação.
 */
public class LivroInvalidoExcecao extends Exception {

    /**
     * Cria uma exceção com uma mensagem específica.
     *
     * @param mensagem descrição do problema encontrado
     */
    public LivroInvalidoExcecao(String mensagem) {
        super(mensagem);
    }
}
