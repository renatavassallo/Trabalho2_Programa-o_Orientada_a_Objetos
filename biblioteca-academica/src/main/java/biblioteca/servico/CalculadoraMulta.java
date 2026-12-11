package biblioteca.servico;

import biblioteca.domain.modelo.Aluno;
import biblioteca.domain.modelo.Pessoa;
import biblioteca.domain.modelo.Professor;

public class CalculadoraMulta {

    private static final double VALOR_BASE_MULTA = 2.00;

    public static double calcular(Pessoa usuario, int diasAtraso) {
        if (diasAtraso <= 0) {
            return 0.0;
        }

        double taxaAcrescimo = 0.0;

        if (usuario instanceof Professor) {
            taxaAcrescimo = 0.10; // 10%
        } else if (usuario instanceof Aluno) {
            taxaAcrescimo = 0.05; // 5%
        }

        return VALOR_BASE_MULTA + (VALOR_BASE_MULTA * taxaAcrescimo * diasAtraso);
    }
}