package br.edu.biblioteca.domain.policies;

import java.math.BigDecimal;
import java.math.RoundingMode;
import br.edu.biblioteca.domain.entities.Pessoa;

/** Calcula multas conforme a taxa do perfil do usuario. */
public class PoliticaMultaPadrao implements PoliticaMulta {

    private static final BigDecimal VALOR_BASE =
        new BigDecimal("2.00");

    @Override
    public BigDecimal calcular(Pessoa usuario,
                               long diasDeAtraso) {

        if (diasDeAtraso <= 0) {
            return new BigDecimal("0.00");
        }

        return VALOR_BASE.add(
            VALOR_BASE
                .multiply(usuario.taxaMultaDiaria())
                .multiply(BigDecimal.valueOf(diasDeAtraso))
        ).setScale(2, RoundingMode.HALF_UP);
    }
}
