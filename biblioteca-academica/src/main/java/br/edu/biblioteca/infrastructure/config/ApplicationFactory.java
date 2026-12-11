package br.edu.biblioteca.infrastructure.config;

import br.edu.biblioteca.adapters.controllers.EmprestimoController;
import br.edu.biblioteca.adapters.controllers.MultaController;
import br.edu.biblioteca.application.usecases.multa.QuitarMultasUsuario;
import br.edu.biblioteca.infrastructure.swing.TelaMultas;
import br.edu.biblioteca.adapters.controllers.LivroController;
import br.edu.biblioteca.adapters.controllers.LoginController;
import br.edu.biblioteca.adapters.controllers.UsuarioController;
import br.edu.biblioteca.adapters.presenters.MensagemPresenter;
import br.edu.biblioteca.application.dto.UsuarioResponse;
import br.edu.biblioteca.application.ports.AuditoriaPort;
import br.edu.biblioteca.application.ports.TransacaoPort;
import br.edu.biblioteca.application.ports.EmprestimoRepository;
import br.edu.biblioteca.application.ports.LivroRepository;
import br.edu.biblioteca.application.ports.MultaRepository;
import br.edu.biblioteca.application.ports.PasswordHasher;
import br.edu.biblioteca.application.ports.UsuarioRepository;
import br.edu.biblioteca.application.usecases.emprestimo.AprovarEmprestimo;
import br.edu.biblioteca.application.usecases.emprestimo.DevolverLivro;
import br.edu.biblioteca.application.usecases.emprestimo.ListarEmprestimosPorStatus;
import br.edu.biblioteca.application.usecases.emprestimo.ListarMeusEmprestimos;
import br.edu.biblioteca.application.usecases.emprestimo.NegarEmprestimo;
import br.edu.biblioteca.application.usecases.emprestimo.SolicitarEmprestimo;
import br.edu.biblioteca.application.usecases.livro.BuscarLivro;
import br.edu.biblioteca.application.usecases.livro.CadastrarLivro;
import br.edu.biblioteca.application.usecases.livro.ListarLivros;
import br.edu.biblioteca.application.usecases.usuario.AutenticarUsuario;
import br.edu.biblioteca.application.usecases.usuario.CadastrarUsuario;
import br.edu.biblioteca.application.usecases.usuario.ExigirAdministrador;
import br.edu.biblioteca.domain.enums.TipoUsuario;
import br.edu.biblioteca.domain.policies.PoliticaMulta;
import br.edu.biblioteca.infrastructure.swing.TelaAdministrador;
import br.edu.biblioteca.infrastructure.swing.TelaBiblioteca;
import br.edu.biblioteca.infrastructure.swing.TelaCadastroUsuario;
import br.edu.biblioteca.infrastructure.swing.TelaGestaoEmprestimos;
import br.edu.biblioteca.infrastructure.swing.TelaLivros;
import br.edu.biblioteca.infrastructure.swing.TelaLogin;
import br.edu.biblioteca.infrastructure.swing.TelaMeusEmprestimos;
import br.edu.biblioteca.infrastructure.swing.TelaUsuario;
import br.edu.biblioteca.infrastructure.swing.componentes.Tema;

import javax.swing.SwingUtilities;

/**
 * Raiz de composiÃ§Ã£o da interface: recebe as implementaÃ§Ãµes externas (banco, seguranÃ§a, auditoria),
 * monta casos de uso e controladores e conduz a navegaÃ§Ã£o entre as telas.
 * As classes internas sÃ³ conhecem abstraÃ§Ãµes, e as implementaÃ§Ãµes concretas entram por aqui.
 */
public class ApplicationFactory {

    private final MensagemPresenter presenter = new MensagemPresenter();
    private final LoginController loginController;
    private final UsuarioController usuarioController;
    private final LivroController livroController;
    private final EmprestimoController emprestimoController;
    private final MultaController multaController;

    /**
     * Monta casos de uso, controladores e presenter a partir das implementaÃ§Ãµes externas recebidas.
     *
     * @param usuarios      implementaÃ§Ã£o do repositÃ³rio de usuÃ¡rios
     * @param livros        implementaÃ§Ã£o do repositÃ³rio de livros
     * @param emprestimos   implementaÃ§Ã£o do repositÃ³rio de emprÃ©stimos
     * @param multas        implementaÃ§Ã£o do repositÃ³rio de multas
     * @param hasher        implementaÃ§Ã£o do hash de senhas
     * @param auditoria     implementaÃ§Ã£o do registro de auditoria
     * @param politicaMulta regra de cÃ¡lculo de multa por atraso
     */
    public ApplicationFactory(UsuarioRepository usuarios, LivroRepository livros,
                              EmprestimoRepository emprestimos, MultaRepository multas,
                              PasswordHasher hasher, AuditoriaPort auditoria, PoliticaMulta politicaMulta, TransacaoPort transacao) {
        ExigirAdministrador administrador = new ExigirAdministrador(usuarios);

        multaController = new MultaController(
            new QuitarMultasUsuario(multas, usuarios, administrador, auditoria, transacao),
            presenter);

        loginController = new LoginController(
                new AutenticarUsuario(usuarios, hasher, auditoria), presenter);
        usuarioController = new UsuarioController(
                new CadastrarUsuario(usuarios, hasher, auditoria, administrador), presenter);
        livroController = new LivroController(
                new CadastrarLivro(livros, auditoria, administrador),
                new ListarLivros(livros),
                new BuscarLivro(livros),
                presenter);
        emprestimoController = new EmprestimoController(
                new SolicitarEmprestimo(usuarios, livros, emprestimos, multas, auditoria, transacao),
                new AprovarEmprestimo(emprestimos, livros, administrador, auditoria, transacao),
                new NegarEmprestimo(emprestimos, administrador, auditoria, transacao),
                new DevolverLivro(emprestimos, livros, multas, politicaMulta, administrador, auditoria, transacao),
                new ListarMeusEmprestimos(emprestimos),
                new ListarEmprestimosPorStatus(emprestimos, administrador),
                presenter);
    }

    /**
     * Aplica o tema visual e abre a tela de login. Pode ser chamado de qualquer thread.
     */
    public void iniciar() {
        Tema.aplicar();
        SwingUtilities.invokeLater(this::abrirLogin);
    }

    private void abrirLogin() {
        new TelaLogin(loginController, this::abrirAreaDe).setVisible(true);
    }

    private void abrirAreaDe(UsuarioResponse usuario) {
        if (usuario.tipo() == TipoUsuario.ADMINISTRADOR) {
            abrirAreaDoAdministrador(usuario);
        } else {
            abrirAreaDoUsuario(usuario);
        }
    }

    private void abrirAreaDoAdministrador(UsuarioResponse administrador) {
        new TelaAdministrador(administrador, presenter, this::abrirLogin,
                new TelaLivros(livroController, administrador),
                new TelaCadastroUsuario(usuarioController, presenter, administrador),
                new TelaGestaoEmprestimos(emprestimoController, presenter, administrador),
                new TelaMultas(multaController, administrador)).exibir();
    }

    private void abrirAreaDoUsuario(UsuarioResponse usuario) {
        new TelaUsuario(usuario, presenter, this::abrirLogin,
                new TelaBiblioteca(livroController, emprestimoController, presenter, usuario),
                new TelaMeusEmprestimos(emprestimoController, presenter, usuario)).exibir();
    }
}
