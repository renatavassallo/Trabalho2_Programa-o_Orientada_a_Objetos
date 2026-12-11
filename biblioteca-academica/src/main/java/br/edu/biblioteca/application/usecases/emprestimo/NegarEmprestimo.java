package br.edu.biblioteca.application.usecases.emprestimo;

import br.edu.biblioteca.application.dto.EmprestimoResponse;
import br.edu.biblioteca.application.ports.AuditoriaPort;
import br.edu.biblioteca.application.ports.TransacaoPort;
import br.edu.biblioteca.application.ports.EmprestimoRepository;
import br.edu.biblioteca.application.usecases.usuario.ExigirAdministrador;
import br.edu.biblioteca.domain.entities.Emprestimo;
import br.edu.biblioteca.domain.exceptions.RegraNegocioException;

/**
 * Caso de uso: o administrador nega uma solicitação de empréstimo.
 */
public class NegarEmprestimo {

    private final EmprestimoRepository emprestimos;
    private final ExigirAdministrador administrador;
    private final AuditoriaPort auditoria;
    private final TransacaoPort transacao;

    /**
     * Cria o caso de uso com os repositórios e serviços de que depende.
     *
     * @param emprestimos   repositório de empréstimos
     * @param administrador regra de autorização
     * @param auditoria     registro das operações
     */
    public NegarEmprestimo(EmprestimoRepository emprestimos, ExigirAdministrador administrador,
                           AuditoriaPort auditoria, TransacaoPort transacao) {
        this.emprestimos = emprestimos;
        this.administrador = administrador;
        this.auditoria = auditoria;
        this.transacao = transacao;
    }

    /**
     * Nega a solicitação; o livro permanece disponível.
     *
     * @param matriculaAdministrador matrícula de quem nega
     * @param idEmprestimo           identificador da solicitação
     * @return empréstimo com situação "negado"
     * @throws RegraNegocioException se quem nega não for administrador, a solicitação não existir
     *                               ou não puder ser negada no estado atual
     */
    public EmprestimoResponse executar(String matriculaAdministrador, int idEmprestimo) throws RegraNegocioException {
        return transacao.executar(() -> executarInterno(matriculaAdministrador, idEmprestimo));
    }

    private EmprestimoResponse executarInterno(String matriculaAdministrador, int idEmprestimo) {
        administrador.verificar(matriculaAdministrador);

        Emprestimo emprestimo = emprestimos.buscarPorId(idEmprestimo)
                .orElseThrow(() -> new RegraNegocioException("Empréstimo não encontrado."));
        emprestimo.negar();
        emprestimos.atualizar(emprestimo);

        auditoria.registrar(matriculaAdministrador, "EMPRESTIMO_NEGADO", "Empréstimo " + idEmprestimo);
        return EmprestimoResponse.de(emprestimo);
    }
}
