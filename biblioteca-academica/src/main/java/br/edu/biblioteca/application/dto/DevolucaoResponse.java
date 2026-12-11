package br.edu.biblioteca.application.dto;

import java.math.BigDecimal;

/**
 * Resultado do registro de uma devolução.
 *
 * @param diasDeAtraso dias de atraso na devolução; zero quando devolvido no prazo
 * @param valorMulta   multa gerada; {@link BigDecimal#ZERO} quando não há atraso
 */
public record DevolucaoResponse(long diasDeAtraso, BigDecimal valorMulta) {

    /**
     * Informa se a devolução gerou multa.
     *
     * @return {@code true} quando o valor da multa é maior que zero
     */
    public boolean houveMulta() {
        return valorMulta.signum() > 0;
    }
}
