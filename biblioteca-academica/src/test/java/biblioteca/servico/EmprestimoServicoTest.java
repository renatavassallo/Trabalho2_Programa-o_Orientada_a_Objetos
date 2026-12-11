package biblioteca.servico;

import biblioteca.domain.excecao.ValidacaoException;
import biblioteca.domain.modelo.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testa os fluxos em memória de solicitação, aprovação, rejeição e devolução.
 *
 * <p>O serviço é singleton e não fornece API pública para reinicialização
 * de dados de teste. Por isso, a classe usa reflexão para isolar suas
 * coleções privadas e configurar uma sessão administrativa de teste.</p>
 */
class EmprestimoServicoTest {
    private SistemaServico sistema;
    private Livro livro;
    private Aluno aluno;
    private Professor professor;
    private Administrador admin;

    /**
     * Limpa o estado compartilhado do singleton e cria dados isolados.
     *
     * @throws ReflectiveOperationException caso os campos privados não possam ser acessados
     */
    @BeforeEach
    void preparar() throws ReflectiveOperationException {
        sistema = SistemaServico.getInstancia();
        Map<String, Pessoa> usuarios = campo("usuariosCadastrados");
        List<Livro> acervo = campo("acervoLivros");
        List<SolicitacaoEmprestimo> solicitacoes = campo("solicitacoes");
        usuarios.clear();
        acervo.clear();
        solicitacoes.clear();

        aluno = new Aluno("A-E01", "Aluno Teste", "senha");
        professor = new Professor("P-E01", "Professor Teste", "senha");
        admin = new Administrador("ADMIN-E01", "Admin Teste", "senha");
        livro = new Livro(9001, "Livro de Teste", "Autor");
        usuarios.put(aluno.getMatricula(), aluno);
        usuarios.put(professor.getMatricula(), professor);
        usuarios.put(admin.getMatricula(), admin);
        acervo.add(livro);
        definirCampo("usuarioLogado", null);
    }

    /** Verifica que uma solicitação válida é registrada como pendente. */
    @Test void registraSolicitacaoPendente() throws Exception {
        sistema.solicitarEmprestimo("9001", aluno);
        List<SolicitacaoEmprestimo> pendentes = sistema.getSolicitacoesPendentes();
        assertEquals(1, pendentes.size());
        assertEquals("PENDENTE", pendentes.get(0).getStatus());
        assertSame(livro, pendentes.get(0).getLivro());
        assertSame(aluno, pendentes.get(0).getUsuario());
        assertTrue(livro.isDisponivel());
    }

    /** Verifica que a busca por título permite solicitar o livro. */
    @Test void solicitaLivroPeloTitulo() throws ValidacaoException {
        sistema.solicitarEmprestimo("Livro de Teste", aluno);
        assertEquals(1, sistema.getSolicitacoesPendentes().size());
    }

    /** Verifica que livro inexistente provoca ValidacaoException. */
    @Test void livroInexistenteNaoPodeSerSolicitado() {
        assertThrows(ValidacaoException.class,
                () -> sistema.solicitarEmprestimo("999999", aluno));
        assertTrue(sistema.getSolicitacoesPendentes().isEmpty());
    }

    /** Verifica que livro indisponível não pode receber nova solicitação. */
    @Test void livroIndisponivelNaoPodeSerSolicitado() {
        livro.emprestar();
        assertThrows(ValidacaoException.class,
                () -> sistema.solicitarEmprestimo("9001", aluno));
    }

    /** Verifica aprovação por uma sessão administrativa. */
    @Test void administradorAprovaSolicitacao() throws Exception {
        sistema.solicitarEmprestimo("9001", aluno);
        SolicitacaoEmprestimo s = sistema.getSolicitacoesPendentes().get(0);
        autenticarAdmin();
        sistema.aprovarSolicitacao(s);
        assertEquals("APROVADO", s.getStatus());
        assertFalse(livro.isDisponivel());
        assertEquals(1, sistema.getEmprestimosAtivos().size());
    }

    /** Verifica rejeição por uma sessão administrativa. */
    @Test void administradorNegaSolicitacao() throws Exception {
        sistema.solicitarEmprestimo("9001", aluno);
        SolicitacaoEmprestimo s = sistema.getSolicitacoesPendentes().get(0);
        autenticarAdmin();
        sistema.negarSolicitacao(s);
        assertEquals("NEGADO", s.getStatus());
        assertTrue(livro.isDisponivel());
        assertTrue(sistema.getSolicitacoesPendentes().isEmpty());
    }

    /** Verifica devolução sem atraso e sem multa. */
    @Test void devolucaoSemAtrasoNaoGeraMulta() throws Exception {
        SolicitacaoEmprestimo s = emprestimoAprovado();
        autenticarAdmin();
        double multa = sistema.realizarDevolucao(s, 0);
        assertEquals(0.0, multa, 0.001);
        assertEquals("DEVOLVIDO", s.getStatus());
        assertTrue(livro.isDisponivel());
        assertEquals(0.0, aluno.getMultaAcumulada(), 0.001);
    }

    /** Verifica cálculo e acumulação de multa de aluno na devolução. */
    @Test void devolucaoAtrasadaDeAlunoAcumulaMulta() throws Exception {
        SolicitacaoEmprestimo s = emprestimoAprovado();
        autenticarAdmin();
        double multa = sistema.realizarDevolucao(s, 2);
        assertEquals(2.20, multa, 0.001);
        assertEquals(2.20, aluno.getMultaAcumulada(), 0.001);
        assertEquals("DEVOLVIDO", s.getStatus());
        assertTrue(livro.isDisponivel());
    }

    /** Verifica que a devolução aplica a taxa de multa de professor. */
    @Test void devolucaoAtrasadaDeProfessorAplicaTaxaCorreta() throws Exception {
        SolicitacaoEmprestimo s = new SolicitacaoEmprestimo(livro, professor);
        s.setStatus("APROVADO");
        livro.emprestar();
        autenticarAdmin();
        double multa = sistema.realizarDevolucao(s, 2);
        assertEquals(2.40, multa, 0.001);
        assertEquals(2.40, professor.getMultaAcumulada(), 0.001);
        assertEquals("DEVOLVIDO", s.getStatus());
        assertTrue(livro.isDisponivel());
    }

    /** Verifica a listagem de livros emprestados ao usuário. */
    @Test void listaLivroEmprestadoDoUsuario() throws Exception {
        emprestimoAprovado();
        List<Livro> emprestados =
                sistema.getLivrosEmprestadosPorUsuario(aluno.getMatricula());
        assertEquals(1, emprestados.size());
        assertSame(livro, emprestados.get(0));
    }

    /**
     * Cria e aprova um empréstimo para os testes de devolução.
     *
     * @return solicitação aprovada
     * @throws Exception caso a preparação da sessão falhe
     */
    private SolicitacaoEmprestimo emprestimoAprovado() throws Exception {
        sistema.solicitarEmprestimo("9001", aluno);
        SolicitacaoEmprestimo s = sistema.getSolicitacoesPendentes().get(0);
        autenticarAdmin();
        sistema.aprovarSolicitacao(s);
        return s;
    }

    /**
     * Configura o administrador como usuário da sessão atual.
     *
     * @throws ReflectiveOperationException caso o campo privado não possa ser acessado
     */
    private void autenticarAdmin() throws ReflectiveOperationException {
        definirCampo("usuarioLogado", admin);
    }

    /**
     * Recupera um campo privado do singleton.
     *
     * @param nome nome do campo
     * @param <T> tipo esperado
     * @return valor do campo
     * @throws ReflectiveOperationException caso o campo não possa ser acessado
     */
    @SuppressWarnings("unchecked")
    private <T> T campo(String nome) throws ReflectiveOperationException {
        Field f = SistemaServico.class.getDeclaredField(nome);
        f.setAccessible(true);
        return (T) f.get(sistema);
    }

    /**
     * Altera um campo privado do singleton para preparar o cenário.
     *
     * @param nome nome do campo
     * @param valor valor a atribuir
     * @throws ReflectiveOperationException caso o campo não possa ser acessado
     */
    private void definirCampo(String nome, Object valor)
            throws ReflectiveOperationException {
        Field f = SistemaServico.class.getDeclaredField(nome);
        f.setAccessible(true);
        f.set(sistema, valor);
    }
}
