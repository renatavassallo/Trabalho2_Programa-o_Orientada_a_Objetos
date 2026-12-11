
package biblioteca.domain.excecao;

/**
 * Exceção lançada quando um campo obrigatório
 * não é preenchido durante uma operação.
 */
public class CampoVazioException extends ValidacaoException {

    /**
     * Cria uma exceção identificando o campo não preenchido.
     *
     * @param campo nome do campo que está vazio
     */
    public CampoVazioException(String campo) {
        super("O campo " + campo + " não pode estar vazio.");
    }
}
