package br.edu.biblioteca.application.usecases.emprestimo;

import br.edu.biblioteca.application.dto.DevolucaoResponse;
import br.edu.biblioteca.application.ports.AuditoriaPort;
import br.edu.biblioteca.application.ports.TransacaoPort;
import br.edu.biblioteca.application.ports.EmprestimoRepository;
import br.edu.biblioteca.application.ports.LivroRepository;
import br.edu.biblioteca.application.ports.MultaRepository;
import br.edu.biblioteca.application.usecases.usuario.ExigirAdministrador;
import br.edu.biblioteca.domain.entities.Emprestimo;
import br.edu.biblioteca.domain.entities.Multa;
import br.edu.biblioteca.domain.exceptions.RegraNegocioException;
import br.edu.biblioteca.domain.policies.PoliticaMulta;

import java.math.BigDecimal;

/**
 * Caso de uso: o administrador registra a devolução de um livro e, havendo atraso, gera a multa.
 */
public class DevolverLivro {

    private final EmprestimoRepository emprestimos;
    private final LivroRepository livros;
    private final MultaRepository multas;
    private final PoliticaMulta politicaMulta;
    private final ExigirAdministrador administrador;
    private final AuditoriaPort auditoria;
    private final TransacaoPort transacao;

    /**
     * Cria o caso de uso com os repositórios e serviços de que depende.
     *
     * @param emprestimos   repositório de empréstimos
     * @param livros        repositório de livros
     * @param multas        repositório de multas
     * @param politicaMulta regra de cálculo da multa por atraso (substituível)
     * @param administrador regra de autorização
     * @param auditoria     registro das operações
     */
    public DevolverLivro(EmprestimoRepository emprestimos, LivroRepository livros, MultaRepository multas,
                         PoliticaMulta politicaMulta, ExigirAdministrador administrador,
                         AuditoriaPort auditoria, TransacaoPort transacao) {
        this.emprestimos = emprestimos;
        this.livros = livros;
        this.multas = multas;
        this.politicaMulta = politicaMulta;
        this.administrador = administrador;
        this.auditoria = auditoria;
        this.transacao = transacao;
    }

    /**
     * Encerra o empréstimo, libera o livro e cobra multa quando a devolução é tardia.
     *
     * @param matriculaAdministrador matrícula de quem registra a devolução
     * @param idEmprestimo           identificador do empréstimo
     * @return dias de atraso e valor da multa gerada (zero se devolvido no prazo)
     * @throws RegraNegocioException se quem registra não for administrador, o empréstimo não existir
     *                               ou não estiver em andamento
     */
    public DevolucaoResponse executar(String matriculaAdministrador, int idEmprestimo) throws RegraNegocioException {
        return transacao.executar(() -> executarInterno(matriculaAdministrador, idEmprestimo));
    }

    private DevolucaoResponse executarInterno(String matriculaAdministrador, int idEmprestimo) {
        administrador.verificar(matriculaAdministrador);

        Emprestimo emprestimo = emprestimos.buscarPorId(idEmprestimo)
                .orElseThrow(() -> new RegraNegocioException("Empréstimo não encontrado."));
        long diasDeAtraso = emprestimo.diasDeAtraso();

        emprestimo.devolver();
        emprestimo.getLivro().devolver();
        emprestimos.atualizar(emprestimo);
        livros.atualizar(emprestimo.getLivro());

        BigDecimal valorMulta = BigDecimal.ZERO;
        if (diasDeAtraso > 0) {
            valorMulta = politicaMulta.calcular(emprestimo.getUsuario(), diasDeAtraso);
            multas.salvar(new Multa(emprestimo, valorMulta));
        }

        auditoria.registrar(matriculaAdministrador, "LIVRO_DEVOLVIDO", "Empréstimo " + idEmprestimo);
        return new DevolucaoResponse(diasDeAtraso, valorMulta);
    }
}
