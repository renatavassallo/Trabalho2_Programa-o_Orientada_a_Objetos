package br.edu.biblioteca.domain.entities;

import br.edu.biblioteca.domain.enums.StatusEmprestimo;
import br.edu.biblioteca.domain.exceptions.RegraNegocioException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/** Controla o ciclo de vida de um emprestimo. */
public class Emprestimo {

    private int id;
    private final Pessoa usuario;
    private final Livro livro;
    private StatusEmprestimo status;
    private final LocalDate dataSolicitacao;
    private LocalDate dataPrevistaDevolucao;
    private LocalDate dataDevolucao;

    /**
     * Cria uma solicitação na data atual, sem prazo de devolução.
     * @param usuario solicitante
     * @param livro livro solicitado
     */
    public Emprestimo(Pessoa usuario, Livro livro) {
        this(0, usuario, livro, StatusEmprestimo.SOLICITADO,
             LocalDate.now(), null, null);
    }

    /**
     * Reconstitui um empréstimo a partir dos dados persistidos.
     * @param id identificador
     * @param usuario usuário associado
     * @param livro livro associado
     * @param status estado armazenado
     * @param dataSolicitacao data da solicitação
     * @param dataPrevistaDevolucao prazo, se definido
     * @param dataDevolucao data efetiva, se devolvido
     */
    public Emprestimo(int id, Pessoa usuario, Livro livro,
                      StatusEmprestimo status,
                      LocalDate dataSolicitacao,
                      LocalDate dataPrevistaDevolucao,
                      LocalDate dataDevolucao) {

        this.id = id;
        this.usuario = Objects.requireNonNull(usuario);
        this.livro = Objects.requireNonNull(livro);
        this.status = Objects.requireNonNull(status);
        this.dataSolicitacao =
            Objects.requireNonNull(dataSolicitacao);
        this.dataPrevistaDevolucao = dataPrevistaDevolucao;
        this.dataDevolucao = dataDevolucao;
    }

    /**
     * Consulta o identificador, ou zero antes da atribuição.
     * @return o identificador, ou zero antes da atribuição
     */
    public int getId() {
        return id;
    }

    /**
     * Atribui o identificador gerado pela persistência uma única vez.
     * @param id identificador positivo
     * @throws RegraNegocioException se o identificador for inválido ou já atribuído
     */
    public void atribuirId(int id) {
        if (this.id != 0 || id <= 0) {
            throw new RegraNegocioException("ID invalido.");
        }

        this.id = id;
    }

    /**
     * Consulta o usuário solicitante.
     * @return o usuário solicitante
     */
    public Pessoa getUsuario() {
        return usuario;
    }

    /**
     * Consulta o livro solicitado.
     * @return o livro solicitado
     */
    public Livro getLivro() {
        return livro;
    }

    /**
     * Consulta o estado atual.
     * @return o estado atual
     */
    public StatusEmprestimo getStatus() {
        return status;
    }

    /**
     * Consulta a data da solicitação.
     * @return a data da solicitação
     */
    public LocalDate getDataSolicitacao() {
        return dataSolicitacao;
    }

    /**
     * Consulta o prazo de devolução, ou null se não definido.
     * @return o prazo de devolução, ou null se não definido
     */
    public LocalDate getDataPrevistaDevolucao() {
        return dataPrevistaDevolucao;
    }

    /**
     * Consulta a data efetiva da devolução, ou null se não devolvido.
     * @return a data efetiva da devolução, ou null se não devolvido
     */
    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    /**
     * Aprova a solicitação e define o prazo conforme o perfil.
     * @throws RegraNegocioException se o estado ou perfil não permitir aprovação
     */
    public void aprovar() {
        exigirStatus(StatusEmprestimo.SOLICITADO);

        if (usuario.getDiasEmprestimo() <= 0) {
            throw new RegraNegocioException(
                "Perfil sem permissao para emprestimo."
            );
        }

        dataPrevistaDevolucao = LocalDate.now()
            .plusDays(usuario.getDiasEmprestimo());

        status = StatusEmprestimo.APROVADO;
    }

    /**
     * Nega uma solicitação ainda pendente.
     * @throws RegraNegocioException se não estiver solicitada
     */
    public void negar() {
        exigirStatus(StatusEmprestimo.SOLICITADO);
        status = StatusEmprestimo.NEGADO;
    }

    /**
     * Registra a devolução na data atual.
     * @throws RegraNegocioException se não estiver aprovado
     */
    public void devolver() {
        exigirStatus(StatusEmprestimo.APROVADO);
        dataDevolucao = LocalDate.now();
        status = StatusEmprestimo.DEVOLVIDO;
    }

    /**
     * Calcula o atraso de um empréstimo aprovado até a data atual.
     * @return dias de atraso ou zero quando não aplicável
     */
    public long diasDeAtraso() {
        if (status != StatusEmprestimo.APROVADO
                || dataPrevistaDevolucao == null) {
            return 0;
        }

        return Math.max(0, ChronoUnit.DAYS.between(
            dataPrevistaDevolucao, LocalDate.now()
        ));
    }

    private void exigirStatus(StatusEmprestimo esperado) {
        if (status != esperado) {
            throw new RegraNegocioException(
                "Operacao invalida para o estado " + status
            );
        }
    }
}
