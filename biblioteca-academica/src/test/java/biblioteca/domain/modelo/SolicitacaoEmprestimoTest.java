package biblioteca.domain.modelo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Testa a criação e a alteração de status de uma solicitação de empréstimo. */
class SolicitacaoEmprestimoTest {
    /** Verifica que uma solicitação nova inicia como PENDENTE. */
    @Test void solicitacaoNovaIniciaPendente() {
        SolicitacaoEmprestimo s = novaSolicitacao();
        assertEquals("PENDENTE", s.getStatus());
    }

    /** Verifica que a solicitação mantém o livro e o usuário informados. */
    @Test void solicitacaoMantemLivroEUsuario() {
        Livro l = new Livro(601, "Java", "Deitel");
        Aluno a = new Aluno("A-S01", "Ana", "senha");
        SolicitacaoEmprestimo s = new SolicitacaoEmprestimo(l, a);
        assertSame(l, s.getLivro());
        assertSame(a, s.getUsuario());
    }

    /** Verifica a alteração do status para APROVADO. */
    @Test void statusPodeSerAprovado() {
        SolicitacaoEmprestimo s = novaSolicitacao();
        s.setStatus("APROVADO");
        assertEquals("APROVADO", s.getStatus());
    }

    /** Verifica a alteração do status para NEGADO. */
    @Test void statusPodeSerNegado() {
        SolicitacaoEmprestimo s = novaSolicitacao();
        s.setStatus("NEGADO");
        assertEquals("NEGADO", s.getStatus());
    }

    /** Verifica a alteração do status para DEVOLVIDO. */
    @Test void statusPodeSerDevolvido() {
        SolicitacaoEmprestimo s = novaSolicitacao();
        s.setStatus("DEVOLVIDO");
        assertEquals("DEVOLVIDO", s.getStatus());
    }

    /** Cria uma solicitação independente para os testes de status. */
    private SolicitacaoEmprestimo novaSolicitacao() {
        return new SolicitacaoEmprestimo(
                new Livro(602, "Livro de Teste", "Autor"),
                new Aluno("A-S02", "Carla", "senha"));
    }
}
