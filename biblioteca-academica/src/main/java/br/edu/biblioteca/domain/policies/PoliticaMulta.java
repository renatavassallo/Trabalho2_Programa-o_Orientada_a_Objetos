package br.edu.biblioteca.domain.policies;

import java.math.BigDecimal;
import br.edu.biblioteca.domain.entities.Pessoa;

/** Define o contrato de calculo de multas. */
public interface PoliticaMulta {

    /**
     * Calcula a multa conforme o perfil e o atraso.
     * @param usuario usuário associado
     * @param diasDeAtraso quantidade de dias de atraso
     * @return valor monetário calculado
     */
    BigDecimal calcular(Pessoa usuario, long diasDeAtraso);
}
