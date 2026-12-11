package biblioteca.servico;

import biblioteca.domain.modelo.Aluno;
import biblioteca.domain.modelo.Professor;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Testa as regras atuais de cálculo de multas para alunos e professores. */
class CalculadoraMultaTest {
    /** Confirma que não há multa quando não existe atraso. */
    @Test void alunoSemAtrasoNaoPagaMulta() {
        assertEquals(0.0, CalculadoraMulta.calcular(
                new Aluno("A-M01", "Aluno", "senha"), 0), 0.001);
    }

    /** Confirma que dias negativos não geram multa. */
    @Test void atrasoNegativoNaoGeraMulta() {
        assertEquals(0.0, CalculadoraMulta.calcular(
                new Aluno("A-M02", "Aluno", "senha"), -1), 0.001);
    }

    /** Confirma a multa-base acrescida de 5% para aluno em um dia de atraso. */
    @Test void alunoComUmDiaDeAtrasoPagaDoisReaisEDezCentavos() {
        assertEquals(2.10, CalculadoraMulta.calcular(
                new Aluno("A-M03", "Aluno", "senha"), 1), 0.001);
    }

    /** Confirma a multa de aluno para dois dias de atraso. */
    @Test void alunoComDoisDiasDeAtrasoPagaDoisReaisEVinteCentavos() {
        assertEquals(2.20, CalculadoraMulta.calcular(
                new Aluno("A-M04", "Aluno", "senha"), 2), 0.001);
    }

    /** Confirma a multa-base acrescida de 10% para professor em um dia de atraso. */
    @Test void professorComUmDiaDeAtrasoPagaDoisReaisEVinteCentavos() {
        assertEquals(2.20, CalculadoraMulta.calcular(
                new Professor("P-M01", "Professor", "senha"), 1), 0.001);
    }

    /** Confirma a multa de professor para dois dias de atraso. */
    @Test void professorComDoisDiasDeAtrasoPagaDoisReaisEQuarentaCentavos() {
        assertEquals(2.40, CalculadoraMulta.calcular(
                new Professor("P-M02", "Professor", "senha"), 2), 0.001);
    }
}
