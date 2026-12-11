package br.edu.biblioteca.application.usecases.emprestimo;

import br.edu.biblioteca.application.dto.EmprestimoResponse;
import br.edu.biblioteca.application.ports.EmprestimoRepository;
import br.edu.biblioteca.application.usecases.usuario.ExigirAdministrador;
import br.edu.biblioteca.domain.enums.StatusEmprestimo;
import br.edu.biblioteca.domain.exceptions.RegraNegocioException;

import java.util.List;

/**
 * Caso de uso: o administrador consulta os empréstimos de todos os usuários em uma determinada situação.
 */
public class ListarEmprestimosPorStatus {

    private final EmprestimoRepository emprestimos;
    private final ExigirAdministrador administrador;

    /**
     * Cria o caso de uso com os repositórios e serviços de que depende.
     *
     * @param emprestimos   repositório de empréstimos
     * @param administrador regra de autorização
     */
    public ListarEmprestimosPorStatus(EmprestimoRepository emprestimos, ExigirAdministrador administrador) {
        this.emprestimos = emprestimos;
        this.administrador = administrador;
    }

    /**
     * Lista os empréstimos na situação informada.
     *
     * @param matriculaAdministrador matrícula de quem consulta
     * @param status                 situação desejada
     * @return empréstimos encontrados, vazia se não houver nenhum
     * @throws RegraNegocioException se quem consulta não for administrador
     */
    public List<EmprestimoResponse> executar(String matriculaAdministrador, StatusEmprestimo status)
            throws RegraNegocioException {
        administrador.verificar(matriculaAdministrador);
        return emprestimos.listarPorStatus(status).stream()
                .map(EmprestimoResponse::de)
                .toList();
    }
}
