package biblioteca.domain.modelo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Testa autenticação, validações e multas acumuladas das entidades Pessoa. */
class PessoaTest {
    /** Verifica que a senha é armazenada como hash BCrypt e pode ser validada. */
    @Test void senhaDoAlunoFicaProtegidaComBCrypt() {
        Aluno a = new Aluno("A-P01", "Maria", "senha123");
        assertNotNull(a.getSenhaHash());
        assertNotEquals("senha123", a.getSenhaHash());
        assertTrue(a.verificarSenha("senha123"));
    }

    /** Verifica que uma senha incorreta não é aceita. */
    @Test void senhaIncorretaNaoEValidada() {
        Aluno a = new Aluno("A-P02", "Maria", "senha123");
        assertFalse(a.verificarSenha("errada"));
    }

    /** Verifica que matrícula vazia é rejeitada. */
    @Test void matriculaVaziaERejeitada() {
        assertThrows(IllegalArgumentException.class,
                () -> new Aluno("", "Maria", "senha123"));
    }

    /** Verifica que nome vazio é rejeitado. */
    @Test void nomeVazioERejeitado() {
        assertThrows(IllegalArgumentException.class,
                () -> new Aluno("A-P03", "", "senha123"));
    }

    /** Verifica a soma das multas acumuladas. */
    @Test void multasSaoAcumuladas() {
        Aluno a = new Aluno("A-P04", "Maria", "senha123");
        a.adicionarMulta(2.10);
        a.adicionarMulta(2.20);
        assertEquals(4.30, a.getMultaAcumulada(), 0.001);
    }

    /** Verifica que o saldo de multas pode ser zerado. */
    @Test void multasPodemSerZeradas() {
        Aluno a = new Aluno("A-P05", "Maria", "senha123");
        a.adicionarMulta(5.00);
        a.zerarMulta();
        assertEquals(0.0, a.getMultaAcumulada(), 0.001);
    }

    /** Verifica o limite e o prazo de empréstimos de aluno. */
    @Test void alunoPossuiLimiteTresEPrazoSeteDias() {
        Aluno a = new Aluno("A-P06", "Maria", "senha123");
        assertEquals(3, a.limiteEmprestimos());
        assertEquals(7, a.getDiasEmprestimo());
    }

    /** Verifica o limite e o prazo de empréstimos de professor. */
    @Test void professorPossuiLimiteCincoEPrazoQuinzeDias() {
        Professor p = new Professor("P-P01", "João", "senha123");
        assertEquals(5, p.limiteEmprestimos());
        assertEquals(15, p.getDiasEmprestimo());
    }
}
