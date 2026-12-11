package br.edu.biblioteca.adapters.controllers;

import br.edu.biblioteca.adapters.presenters.MensagemPresenter;
import br.edu.biblioteca.adapters.presenters.Resultado;
import br.edu.biblioteca.application.dto.DevolucaoResponse;
import br.edu.biblioteca.application.dto.EmprestimoResponse;
import br.edu.biblioteca.application.usecases.emprestimo.AprovarEmprestimo;
import br.edu.biblioteca.application.usecases.emprestimo.DevolverLivro;
import br.edu.biblioteca.application.usecases.emprestimo.ListarEmprestimosPorStatus;
import br.edu.biblioteca.application.usecases.emprestimo.ListarMeusEmprestimos;
import br.edu.biblioteca.application.usecases.emprestimo.NegarEmprestimo;
import br.edu.biblioteca.application.usecases.emprestimo.SolicitarEmprestimo;
import br.edu.biblioteca.domain.enums.StatusEmprestimo;

import java.util.List;

/**
 * Ponte entre as telas de empréstimo e os casos de uso do ciclo de empréstimo.
 */
public class EmprestimoController {

    private final SolicitarEmprestimo solicitarEmprestimo;
    private final AprovarEmprestimo aprovarEmprestimo;
    private final NegarEmprestimo negarEmprestimo;
    private final DevolverLivro devolverLivro;
    private final ListarMeusEmprestimos listarMeusEmprestimos;
    private final ListarEmprestimosPorStatus listarPorStatus;
    private final MensagemPresenter presenter;
    private final ExecutorSeguro executor;

    /**
     * Cria o controlador ligado aos casos de uso de que depende.
     *
     * @param solicitarEmprestimo   caso de uso de solicitação
     * @param aprovarEmprestimo     caso de uso de aprovação
     * @param negarEmprestimo       caso de uso de negação
     * @param devolverLivro         caso de uso de devolução
     * @param listarMeusEmprestimos consulta dos empréstimos de um usuário
     * @param listarPorStatus       consulta administrativa por situação
     * @param presenter             formatação das mensagens
     */
    public EmprestimoController(SolicitarEmprestimo solicitarEmprestimo, AprovarEmprestimo aprovarEmprestimo,
                                NegarEmprestimo negarEmprestimo, DevolverLivro devolverLivro,
                                ListarMeusEmprestimos listarMeusEmprestimos,
                                ListarEmprestimosPorStatus listarPorStatus, MensagemPresenter presenter) {
        this.solicitarEmprestimo = solicitarEmprestimo;
        this.aprovarEmprestimo = aprovarEmprestimo;
        this.negarEmprestimo = negarEmprestimo;
        this.devolverLivro = devolverLivro;
        this.listarMeusEmprestimos = listarMeusEmprestimos;
        this.listarPorStatus = listarPorStatus;
        this.presenter = presenter;
        this.executor = new ExecutorSeguro(presenter);
    }

    /**
     * Solicita o empréstimo de um livro.
     *
     * @param matriculaUsuario matrícula de quem solicita
     * @param codigoLivro      código do livro desejado
     * @return solicitação registrada, ou mensagem explicando a recusa
     */
    public Resultado<EmprestimoResponse> solicitar(String matriculaUsuario, int codigoLivro) {
        return executor.executar(() -> solicitarEmprestimo.executar(matriculaUsuario, codigoLivro),
                presenter::emprestimoSolicitado);
    }

    /**
     * Aprova uma solicitação de empréstimo.
     *
     * @param matriculaAdministrador matrícula de quem aprova
     * @param idEmprestimo           solicitação a aprovar
     * @return empréstimo aprovado, ou mensagem explicando a falha
     */
    public Resultado<EmprestimoResponse> aprovar(String matriculaAdministrador, int idEmprestimo) {
        return executor.executar(() -> aprovarEmprestimo.executar(matriculaAdministrador, idEmprestimo),
                presenter::emprestimoAprovado);
    }

    /**
     * Nega uma solicitação de empréstimo.
     *
     * @param matriculaAdministrador matrícula de quem nega
     * @param idEmprestimo           solicitação a negar
     * @return empréstimo negado, ou mensagem explicando a falha
     */
    public Resultado<EmprestimoResponse> negar(String matriculaAdministrador, int idEmprestimo) {
        return executor.executar(() -> negarEmprestimo.executar(matriculaAdministrador, idEmprestimo),
                emprestimo -> presenter.emprestimoNegado());
    }

    /**
     * Registra a devolução de um livro.
     *
     * @param matriculaAdministrador matrícula de quem registra a devolução
     * @param idEmprestimo           empréstimo devolvido
     * @return resultado da devolução, ou mensagem explicando a falha
     */
    public Resultado<DevolucaoResponse> devolver(String matriculaAdministrador, int idEmprestimo) {
        return executor.executar(() -> devolverLivro.executar(matriculaAdministrador, idEmprestimo),
                presenter::devolucaoRegistrada);
    }

    /**
     * Consulta os empréstimos de um usuário.
     *
     * @param matriculaUsuario matrícula do usuário
     * @return empréstimos do usuário
     */
    public Resultado<List<EmprestimoResponse>> listarDoUsuario(String matriculaUsuario) {
        return executor.executar(() -> listarMeusEmprestimos.executar(matriculaUsuario),
                lista -> presenter.resumoDaBusca(lista.size()));
    }

    /**
     * Consulta, como administrador, os empréstimos que estão em uma determinada situação.
     *
     * @param matriculaAdministrador matrícula de quem consulta
     * @param status                 situação desejada
     * @return empréstimos na situação informada
     */
    public Resultado<List<EmprestimoResponse>> listarPorStatus(String matriculaAdministrador,
                                                               StatusEmprestimo status) {
        return executor.executar(() -> listarPorStatus.executar(matriculaAdministrador, status),
                lista -> presenter.resumoDaBusca(lista.size()));
    }
}
