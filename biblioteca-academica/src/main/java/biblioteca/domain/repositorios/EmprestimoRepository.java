
package biblioteca.domain.repositorios;

import biblioteca.domain.modelo.Livro;
import biblioteca.domain.modelo.SolicitacaoEmprestimo;
import java.util.List;

/**
 * Define as operações de persistência e consulta relacionadas
 * às solicitações e aos empréstimos de livros da biblioteca.
 *
 * Estabelece o contrato utilizado pelos serviços da aplicação,
 * independentemente da tecnologia de persistência adotada.
 */
public interface EmprestimoRepository {

    /**
     * Registra uma nova solicitação de empréstimo.
     *
     * @param solicitacao solicitação realizada pelo usuário
     */
    void solicitar(SolicitacaoEmprestimo solicitacao);

    /**
     * Lista todas as solicitações que aguardam aprovação.
     *
     * @return lista de solicitações pendentes
     */
    List<SolicitacaoEmprestimo> listarPendentes();

    /**
     * Lista os empréstimos que foram aprovados e permanecem ativos.
     *
     * @return lista de empréstimos ativos
     */
    List<SolicitacaoEmprestimo> listarAtivos();

    /**
     * Consulta os livros atualmente emprestados por determinado usuário.
     *
     * @param matricula matrícula do usuário
     * @return lista de livros emprestados pelo usuário
     */
    List<Livro> listarLivrosEmprestadosPorUsuario(String matricula);

    /**
     * Aprova uma solicitação de empréstimo e registra o administrador
     * responsável pela operação.
     *
     * @param matriculaUsuario matrícula do usuário solicitante
     * @param codigoLivro código identificador do livro
     * @param matriculaAdmin matrícula do administrador responsável
     */
    void aprovarEmprestimo(
            String matriculaUsuario,
            int codigoLivro,
            String matriculaAdmin);

    /**
     * Nega uma solicitação de empréstimo.
     *
     * @param matriculaUsuario matrícula do usuário solicitante
     * @param codigoLivro código identificador do livro
     * @param matriculaAdmin matrícula do administrador responsável
     */
    void negarEmprestimo(
            String matriculaUsuario,
            int codigoLivro,
            String matriculaAdmin);

    /**
     * Registra a devolução de um livro e as informações
     * relacionadas à eventual multa por atraso.
     *
     * @param matriculaUsuario matrícula do usuário responsável
     * @param codigoLivro código identificador do livro devolvido
     * @param diasAtraso quantidade de dias de atraso
     * @param valorMulta valor da multa calculada
     * @param matriculaAdmin matrícula do administrador responsável
     */
    void registrarDevolucao(
            String matriculaUsuario,
            int codigoLivro,
            int diasAtraso,
            double valorMulta,
            String matriculaAdmin);
}
