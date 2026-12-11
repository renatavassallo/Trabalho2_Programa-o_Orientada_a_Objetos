
package biblioteca.domain.excecao;

/**
 * Exceção lançada quando se tenta cadastrar um livro
 * utilizando um código que já existe no acervo.
 */
public class LivroJaCadastradoException extends ValidacaoException {

    /**
     * Cria uma exceção indicando que o livro já está cadastrado.
     */
    public LivroJaCadastradoException() {
        super("Já existe um livro cadastrado com este código.");
    }
}
