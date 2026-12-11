package br.edu.biblioteca.domain;

import br.edu.biblioteca.domain.entities.*;
import br.edu.biblioteca.domain.enums.StatusEmprestimo;
import br.edu.biblioteca.domain.exceptions.RegraNegocioException;
import br.edu.biblioteca.domain.policies.PoliticaMultaPadrao;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class RegrasNegocioTest {

    private final Pessoa aluno =
        new Aluno("2024001", "Aluno Teste", "hash-teste");

    private final Pessoa professor =
        new Professor("PROF01", "Professor Teste", "hash-teste");

    private final Livro livro =
        new Livro(101, "Clean Code", "Robert Martin");

    @Test
    void alunoPossuiLimiteDeTresLivros() {
        assertEquals(3, aluno.limiteEmprestimos());
    }

    @Test
    void professorPossuiLimiteDeCincoLivros() {
        assertEquals(5, professor.limiteEmprestimos());
    }

    @Test
    void perfisPossuemPrazosDiferentes() {
        assertEquals(7, aluno.getDiasEmprestimo());
        assertEquals(15, professor.getDiasEmprestimo());
    }

    @Test
    void novoEmprestimoNasceSolicitado() {
        Emprestimo e = new Emprestimo(aluno, livro);

        assertEquals(StatusEmprestimo.SOLICITADO, e.getStatus());
        assertNull(e.getDataPrevistaDevolucao());
    }

    @Test
    void aprovarDefinePrazoDoAluno() {
        Emprestimo e = new Emprestimo(aluno, livro);
        e.aprovar();

        assertEquals(StatusEmprestimo.APROVADO, e.getStatus());
        assertEquals(LocalDate.now().plusDays(7),
            e.getDataPrevistaDevolucao());
    }

    @Test
    void aprovarDefinePrazoDoProfessor() {
        Emprestimo e = new Emprestimo(professor, livro);
        e.aprovar();

        assertEquals(LocalDate.now().plusDays(15),
            e.getDataPrevistaDevolucao());
    }

    @Test
    void naoPermiteAprovarDuasVezes() {
        Emprestimo e = new Emprestimo(aluno, livro);
        e.aprovar();

        assertThrows(RegraNegocioException.class, e::aprovar);
    }

    @Test
    void naoPermiteDevolverSemAprovacao() {
        Emprestimo e = new Emprestimo(aluno, livro);

        assertThrows(RegraNegocioException.class, e::devolver);
    }

    @Test
    void emprestimoNegadoNaoPodeSerAprovado() {
        Emprestimo e = new Emprestimo(aluno, livro);
        e.negar();

        assertEquals(StatusEmprestimo.NEGADO, e.getStatus());
        assertThrows(RegraNegocioException.class, e::aprovar);
    }

    @Test
    void devolucaoEncerraEmprestimo() {
        Emprestimo e = new Emprestimo(aluno, livro);
        e.aprovar();
        e.devolver();

        assertEquals(StatusEmprestimo.DEVOLVIDO, e.getStatus());
        assertEquals(LocalDate.now(), e.getDataDevolucao());
    }

    @Test
    void identificaCincoDiasDeAtraso() {
        Emprestimo e = new Emprestimo(
            1, aluno, livro, StatusEmprestimo.APROVADO,
            LocalDate.now().minusDays(12),
            LocalDate.now().minusDays(5), null
        );

        assertEquals(5, e.diasDeAtraso());
    }

    @Test
    void calculaMultaDoAluno() {
        PoliticaMultaPadrao politica = new PoliticaMultaPadrao();

        assertEquals(new BigDecimal("2.50"),
            politica.calcular(aluno, 5));
    }

    @Test
    void calculaMultaDoProfessor() {
        PoliticaMultaPadrao politica = new PoliticaMultaPadrao();

        assertEquals(new BigDecimal("3.00"),
            politica.calcular(professor, 5));
    }

    @Test
    void naoGeraMultaSemAtraso() {
        PoliticaMultaPadrao politica = new PoliticaMultaPadrao();

        assertEquals(new BigDecimal("0.00"),
            politica.calcular(aluno, 0));
    }

    @Test
    void pagamentoQuitaMulta() {
        Multa multa = new Multa(
            new Emprestimo(aluno, livro),
            new BigDecimal("2.50")
        );

        assertFalse(multa.isPaga());
        multa.pagar();
        assertTrue(multa.isPaga());
    }

    @Test
    void naoPermitePagarMultaDuasVezes() {
        Multa multa = new Multa(
            new Emprestimo(aluno, livro),
            new BigDecimal("2.50")
        );

        multa.pagar();
        assertThrows(RegraNegocioException.class, multa::pagar);
    }
}