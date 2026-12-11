package br.edu.biblioteca.application.usecases.emprestimo;

import br.edu.biblioteca.application.dto.EmprestimoResponse;
import br.edu.biblioteca.application.ports.AuditoriaPort;
import br.edu.biblioteca.application.ports.TransacaoPort;
import br.edu.biblioteca.application.ports.EmprestimoRepository;
import br.edu.biblioteca.application.ports.LivroRepository;
import br.edu.biblioteca.application.usecases.usuario.ExigirAdministrador;
import br.edu.biblioteca.domain.entities.Emprestimo;
import br.edu.biblioteca.domain.entities.Livro;
import br.edu.biblioteca.domain.enums.StatusEmprestimo;
import br.edu.biblioteca.domain.exceptions.LivroIndisponivelException;
import br.edu.biblioteca.domain.exceptions.RegraNegocioException;

/**
 * Caso de uso: o administrador aprova uma solicitação, retirando o livro de circulação.
 */
public class AprovarEmprestimo {

    private final EmprestimoRepository emprestimos;
    private final LivroRepository livros;
    private final ExigirAdministrador administrador;
    private final AuditoriaPort auditoria;
    private final TransacaoPort transacao;

    /**
     * Cria o caso de uso com os repositórios e serviços de que depende.
     *
     * @param emprestimos   repositório de empréstimos
     * @param livros        repositório de livros
     * @param administrador regra de autorização
     * @param auditoria     registro das operações
     */
    public AprovarEmprestimo(EmprestimoRepository emprestimos, LivroRepository livros,
                             ExigirAdministrador administrador, AuditoriaPort auditoria, TransacaoPort transacao) {
        this.emprestimos = emprestimos;
        this.livros = livros;
        this.administrador = administrador;
        this.auditoria = auditoria;
        this.transacao = transacao;
    }

    /**
     * Aprova a solicitação e marca o livro como emprestado.
     *
     * @param matriculaAdministrador matrícula de quem aprova
     * @param idEmprestimo           identificador da solicitação
     * @return empréstimo aprovado, já com o prazo de devolução
     * @throws LivroIndisponivelException se outro empréstimo já retirou o livro
     * @throws RegraNegocioException      se quem aprova não for administrador, a solicitação não existir
     *                                    ou não puder ser aprovada no estado atual
     */
    public EmprestimoResponse executar(String matriculaAdministrador, int idEmprestimo) throws RegraNegocioException {
        return transacao.executar(() -> executarInterno(matriculaAdministrador, idEmprestimo));
    }

    private EmprestimoResponse executarInterno(String matriculaAdministrador, int idEmprestimo) {
        administrador.verificar(matriculaAdministrador);

        Emprestimo emprestimo = emprestimos.buscarPorId(idEmprestimo)
                .orElseThrow(() -> new RegraNegocioException("Empréstimo não encontrado."));
        Livro livro = emprestimo.getLivro();
        // A disponibilidade só importa para solicitações pendentes; nos demais estados,
        // quem rejeita a aprovação é o próprio empréstimo (com mensagem sobre o estado).
        boolean pendente = emprestimo.getStatus() == StatusEmprestimo.SOLICITADO;
        if (pendente && !livro.isDisponivel()) {
            throw new LivroIndisponivelException(
                    "O livro \"" + livro.getTitulo() + "\" já foi emprestado a outro usuário.");
        }

        emprestimo.aprovar();
        livro.emprestar();
        emprestimos.atualizar(emprestimo);
        livros.atualizar(livro);

        auditoria.registrar(matriculaAdministrador, "EMPRESTIMO_APROVADO", "Empréstimo " + idEmprestimo);
        return EmprestimoResponse.de(emprestimo);
    }
}
