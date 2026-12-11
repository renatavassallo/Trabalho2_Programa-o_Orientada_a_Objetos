
package biblioteca.domain.modelo;

/**
 * Representa uma solicitação de empréstimo de um livro
 * realizada por um usuário da biblioteca.
 *
 * Armazena o livro solicitado, o usuário responsável
 * e o estado atual da solicitação.
 */
public class SolicitacaoEmprestimo {

    private Livro livro;
    private Pessoa usuario;
    private String status;

    /**
     * Cria uma solicitação de empréstimo com status inicial pendente.
     *
     * @param livro livro solicitado pelo usuário
     * @param usuario pessoa que realizou a solicitação
     */
    public SolicitacaoEmprestimo(Livro livro, Pessoa usuario) {
        this.livro = livro;
        this.usuario = usuario;
        this.status = "PENDENTE";
    }

    /**
     * Retorna o livro associado à solicitação.
     *
     * @return livro solicitado
     */
    public Livro getLivro() {
        return livro;
    }

    /**
     * Retorna o usuário responsável pela solicitação.
     *
     * @return usuário que solicitou o empréstimo
     */
    public Pessoa getUsuario() {
        return usuario;
    }

    /**
     * Retorna o estado atual da solicitação.
     *
     * @return status da solicitação
     */
    public String getStatus() {
        return status;
    }

    /**
     * Atualiza o estado da solicitação de empréstimo.
     *
     * @param status novo estado da solicitação
     */
    public void setStatus(String status) {
        this.status = status;
    }
}
