
package biblioteca.domain.excecao;

/**
 * Exceção lançada quando um código informado
 * não corresponde a um número positivo válido.
 */
public class CodigoInvalidoException extends ValidacaoException {

    /**
     * Cria uma exceção indicando que o código informado
     * deve ser maior que zero.
     */
    public CodigoInvalidoException() {
        super("O código deve ser um número maior que zero.");
    }
}
