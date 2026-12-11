package br.edu.biblioteca.domain.entities;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import br.edu.biblioteca.domain.exceptions.RegraNegocioException;

/** Representa uma multa gerada por atraso. */
public class Multa {

    private final Emprestimo emprestimo;
    private final BigDecimal valor;
    private final LocalDate dataGeracao;
    private boolean paga;

    /**
     * Cria uma multa pendente na data atual.
     * @param emprestimo empréstimo associado
     * @param valor valor monetário positivo
     * @throws RegraNegocioException se o valor for inválido
     */
    public Multa(Emprestimo emprestimo, BigDecimal valor) {
        this.emprestimo = Objects.requireNonNull(emprestimo);

        if (valor == null || valor.signum() <= 0) {
            throw new RegraNegocioException(
                "Valor da multa invalido."
            );
        }

        this.valor = valor;
        this.dataGeracao = LocalDate.now();
        this.paga = false;
    }

    /**
     * Consulta o empréstimo associado.
     * @return o empréstimo associado
     */
    public Emprestimo getEmprestimo() {
        return emprestimo;
    }

    /**
     * Consulta o valor da multa.
     * @return o valor da multa
     */
    public BigDecimal getValor() {
        return valor;
    }

    /**
     * Consulta a data de geração.
     * @return a data de geração
     */
    public LocalDate getDataGeracao() {
        return dataGeracao;
    }

    /**
     * Consulta a situação de pagamento.
     * @return a situação de pagamento
     */
    public boolean isPaga() {
        return paga;
    }

    /**
     * Marca a multa como paga.
     * @throws RegraNegocioException se já estiver paga
     */
    public void pagar() {
        if (paga) {
            throw new RegraNegocioException(
                "A multa ja foi paga."
            );
        }

        paga = true;
    }
}
