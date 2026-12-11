
package biblioteca.domain.excecao;

/**
 * Exceção base para representar erros de validação
 * dos dados utilizados nas operações da biblioteca.
 *
 * Estende IllegalArgumentException para permitir
 * o tratamento de argumentos inválidos.
 */
public class ValidacaoException extends IllegalArgumentException {

    /**
     * Cria uma exceção de validação com uma mensagem descritiva.
     *
     * @param mensagem descrição do erro de validação
     */
    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
