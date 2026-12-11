package biblioteca.servico;

import biblioteca.domain.modelo.Administrador;
import biblioteca.domain.modelo.Aluno;
import biblioteca.domain.modelo.Livro;
import biblioteca.domain.modelo.Pessoa;
import biblioteca.domain.modelo.SolicitacaoEmprestimo;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes de autenticação, BCrypt, autorização e sessões.
 */
public class SistemaServicoTest {

    private SistemaServico sistema;

    private String matriculaUnica() {
        return "TESTE_" + UUID.randomUUID();
    }

    private Aluno criarAluno(String senha) {
        Aluno aluno = new Aluno(
                matriculaUnica(),
                "Aluno de Teste",
                senha
        );
        assertTrue(sistema.cadastrarUsuario(aluno));
        return aluno;
    }

    @BeforeEach
    void prepararTeste() {
        sistema = SistemaServico.getInstancia();
        sistema.encerrarSessao();
    }

    @AfterEach
    void limparSessao() {
        sistema.encerrarSessao();
    }

    @Test
    void deveRealizarLoginComCredenciaisCorretas() {
        Aluno aluno = criarAluno("senha123");

        Pessoa resultado = sistema.realizarLogin(
                aluno.getMatricula(),
                "senha123"
        );

        assertNotNull(resultado);
        assertEquals(aluno.getMatricula(), resultado.getMatricula());
    }

    @Test
    void naoDeveRealizarLoginComSenhaIncorreta() {
        Aluno aluno = criarAluno("senhaCorreta");

        assertNull(sistema.realizarLogin(
                aluno.getMatricula(),
                "senhaErrada"
        ));
    }

    @Test
    void naoDeveRealizarLoginComMatriculaInexistente() {
        assertNull(sistema.realizarLogin(
                matriculaUnica(),
                "qualquerSenha"
        ));
    }

    @Test
    void deveArmazenarSenhaComoHashBCrypt() {
        Aluno aluno = criarAluno("SenhaSegura123");

        String hash = aluno.getSenha();

        assertNotNull(hash);
        assertNotEquals("SenhaSegura123", hash);
        assertTrue(hash.matches(
                "\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}"
        ));

        assertTrue(aluno.verificarSenha("SenhaSegura123"));
        assertFalse(aluno.verificarSenha("SenhaErrada"));
    }

    @Test
    void naoDeveAceitarSenhaPadraoDoAdministrador() {
        assertNull(sistema.realizarLogin(
                "admin",
                "admin123"
        ));
    }

    @Test
    void naoDevePermitirCadastroPublicoDeAdministrador() {
        Administrador administrador = new Administrador(
                matriculaUnica(),
                "Administrador Indevido",
                "SenhaSegura123"
        );

        assertFalse(sistema.cadastrarUsuario(administrador));

        assertNull(sistema.realizarLogin(
                administrador.getMatricula(),
                "SenhaSegura123"
        ));
    }

    @Test
    void naoDevePermitirCadastroDeLivroSemAdministrador() {
        Livro livro = new Livro(
                99991,
                "Livro Restrito",
                "Autor Teste"
        );

        assertThrows(SecurityException.class,
                () -> sistema.cadastrarLivro(livro));
    }

    @Test
    void naoDevePermitirCadastroDeLivroPorAlunoAutenticado() {
        Aluno aluno = criarAluno("SenhaSegura123");

        assertNotNull(sistema.iniciarSessao(
                aluno.getMatricula(),
                "SenhaSegura123",
                false
        ));

        Livro livro = new Livro(
                99992,
                "Livro Restrito ao Administrador",
                "Autor Teste"
        );

        assertThrows(SecurityException.class,
                () -> sistema.cadastrarLivro(livro));
    }

    @Test
    void naoDevePermitirAprovacaoSemAdministrador() {
        Livro livro = new Livro(
                99993,
                "Livro para Aprovacao",
                "Autor Teste"
        );

        Aluno aluno = criarAluno("SenhaSegura123");

        SolicitacaoEmprestimo solicitacao =
                new SolicitacaoEmprestimo(livro, aluno);

        assertThrows(SecurityException.class,
                () -> sistema.aprovarSolicitacao(solicitacao));

        assertEquals("PENDENTE", solicitacao.getStatus());
        assertTrue(livro.isDisponivel());
    }

    @Test
    void naoDevePermitirRecusaSemAdministrador() {
        Livro livro = new Livro(
                99994,
                "Livro para Recusa",
                "Autor Teste"
        );

        Aluno aluno = criarAluno("SenhaSegura123");

        SolicitacaoEmprestimo solicitacao =
                new SolicitacaoEmprestimo(livro, aluno);

        assertThrows(SecurityException.class,
                () -> sistema.negarSolicitacao(solicitacao));

        assertEquals("PENDENTE", solicitacao.getStatus());
    }

    @Test
    void naoDevePermitirDevolucaoSemAdministrador() {
        Livro livro = new Livro(
                99995,
                "Livro para Devolucao",
                "Autor Teste"
        );

        Aluno aluno = criarAluno("SenhaSegura123");

        SolicitacaoEmprestimo solicitacao =
                new SolicitacaoEmprestimo(livro, aluno);

        solicitacao.setStatus("APROVADO");
        livro.emprestar();

        assertThrows(SecurityException.class,
                () -> sistema.realizarDevolucao(solicitacao, 0));

        assertEquals("APROVADO", solicitacao.getStatus());
        assertFalse(livro.isDisponivel());
    }

    @Test
    void naoDevePermitirCadastroDeLivroDepoisDoLogout() {
        Aluno aluno = criarAluno("SenhaSegura123");

        assertNotNull(sistema.iniciarSessao(
                aluno.getMatricula(),
                "SenhaSegura123",
                false
        ));

        sistema.encerrarSessao();

        Livro livro = new Livro(
                99996,
                "Livro Apos Logout",
                "Autor Teste"
        );

        assertThrows(SecurityException.class,
                () -> sistema.cadastrarLivro(livro));
    }

    @Test
    void deveLimparUsuarioLogadoAoEncerrarSessao()
            throws Exception {

        Aluno aluno = criarAluno("SenhaSegura123");

        Pessoa autenticado = sistema.iniciarSessao(
                aluno.getMatricula(),
                "SenhaSegura123",
                false
        );

        assertNotNull(autenticado);

        Field campo = SistemaServico.class
                .getDeclaredField("usuarioLogado");

        campo.setAccessible(true);

        assertSame(autenticado, campo.get(sistema));

        sistema.encerrarSessao();

        assertNull(campo.get(sistema));
    }

    @Test
    void naoDevePermitirAlunoNoLoginAdministrativo() {
        Aluno aluno = criarAluno("SenhaSegura123");

        assertNull(sistema.iniciarSessao(
                aluno.getMatricula(),
                "SenhaSegura123",
                true
        ));
    }

    @Test
    void loginInvalidoDeveEncerrarSessaoAnterior()
            throws Exception {

        Aluno aluno = criarAluno("SenhaSegura123");

        assertNotNull(sistema.iniciarSessao(
                aluno.getMatricula(),
                "SenhaSegura123",
                false
        ));

        assertNull(sistema.iniciarSessao(
                aluno.getMatricula(),
                "senhaIncorreta",
                false
        ));

        Field campo = SistemaServico.class
                .getDeclaredField("usuarioLogado");

        campo.setAccessible(true);

        assertNull(campo.get(sistema));
    }
}
