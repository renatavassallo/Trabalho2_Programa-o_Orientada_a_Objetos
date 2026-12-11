package br.edu.biblioteca.infrastructure.swing;

import br.edu.biblioteca.adapters.controllers.UsuarioController;
import br.edu.biblioteca.adapters.presenters.MensagemPresenter;
import br.edu.biblioteca.application.dto.UsuarioResponse;
import br.edu.biblioteca.domain.enums.TipoUsuario;
import br.edu.biblioteca.infrastructure.swing.componentes.BotaoTema;
import br.edu.biblioteca.infrastructure.swing.componentes.Componentes;
import br.edu.biblioteca.infrastructure.swing.componentes.Feedback;
import br.edu.biblioteca.infrastructure.swing.componentes.Formulario;
import br.edu.biblioteca.infrastructure.swing.componentes.Tarefas;
import br.edu.biblioteca.infrastructure.swing.componentes.Tema;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.util.Arrays;

/**
 * Área do administrador para cadastrar alunos, professores e outros administradores.
 */
public class TelaCadastroUsuario extends JPanel {

    private static final String SENHAS_DIFERENTES = "A confirmação não é igual à senha digitada.";

    private final UsuarioController controller;
    private final UsuarioResponse administrador;

    private final JComboBox<TipoUsuario> campoTipo = Componentes.combo(TipoUsuario.values());
    private final JTextField campoMatricula = Componentes.campoTexto(22);
    private final JTextField campoNome = Componentes.campoTexto(22);
    private final JPasswordField campoSenha = Componentes.campoSenha(22);
    private final JPasswordField campoConfirmacao = Componentes.campoSenha(22);
    private final Feedback feedback = new Feedback();
    private final BotaoTema botaoCadastrar = new BotaoTema("Cadastrar usuário", BotaoTema.Estilo.PRIMARIO);

    /**
     * Monta os componentes da tela e liga os eventos às ações dos controladores.
     *
     * @param controller    controlador de usuários
     * @param presenter     tradução dos perfis para texto
     * @param administrador administrador autenticado, responsável pelos cadastros
     */
    public TelaCadastroUsuario(UsuarioController controller, MensagemPresenter presenter,
                               UsuarioResponse administrador) {
        super(new BorderLayout(0, 20));
        this.controller = controller;
        this.administrador = administrador;
        setBackground(Tema.FUNDO);
        Componentes.definirRotulos(campoTipo, presenter::rotulo);

        add(Componentes.cabecalho("Cadastro de usuários",
                "Registre alunos, professores e administradores com acesso ao sistema."), BorderLayout.NORTH);

        JPanel superior = new JPanel(new BorderLayout());
        superior.setOpaque(false);
        superior.add(montarCartao(), BorderLayout.NORTH);
        add(superior, BorderLayout.CENTER);

        botaoCadastrar.addActionListener(e -> cadastrar());
        Componentes.aoPressionarEnter(this::cadastrar, campoMatricula, campoNome, campoSenha, campoConfirmacao);
    }

    private JPanel montarCartao() {
        Formulario formulario = new Formulario();
        formulario.adicionarLinhaDeCampos(
                new String[]{"Tipo de usuário", "Matrícula"},
                new JComponent[]{campoTipo, campoMatricula},
                new double[]{1, 1});
        formulario.adicionarCampo("Nome completo", campoNome, 2);
        formulario.adicionarLinhaDeCampos(
                new String[]{"Senha (mínimo de 6 caracteres)", "Confirmar senha"},
                new JComponent[]{campoSenha, campoConfirmacao},
                new double[]{1, 1});

        JPanel acoes = new JPanel(new BorderLayout(16, 0));
        acoes.setOpaque(false);
        acoes.add(feedback, BorderLayout.CENTER);
        acoes.add(botaoCadastrar, BorderLayout.EAST);
        formulario.adicionarLinha(acoes, 12, 2);

        JPanel cartao = Componentes.cartao();
        cartao.setLayout(new BorderLayout());
        cartao.add(formulario, BorderLayout.CENTER);
        return cartao;
    }

    private void cadastrar() {
        feedback.limpar();
        String senha = new String(campoSenha.getPassword());
        String confirmacao = new String(campoConfirmacao.getPassword());
        if (!senha.equals(confirmacao)) {
            feedback.erro(SENHAS_DIFERENTES);
            campoConfirmacao.requestFocusInWindow();
            return;
        }

        TipoUsuario tipo = (TipoUsuario) campoTipo.getSelectedItem();
        String matricula = campoMatricula.getText();
        String nome = campoNome.getText();

        Tarefas.executar(this,
                () -> controller.cadastrar(administrador.matricula(), tipo, matricula, nome, senha),
                resultado -> {
                    if (resultado.sucesso()) {
                        limparCampos();
                        feedback.sucesso(resultado.mensagem());
                    } else {
                        feedback.erro(resultado.mensagem());
                    }
                }, botaoCadastrar);
    }

    private void limparCampos() {
        campoMatricula.setText("");
        campoNome.setText("");
        char[] senha = campoSenha.getPassword();
        Arrays.fill(senha, '\0');
        campoSenha.setText("");
        campoConfirmacao.setText("");
        campoMatricula.requestFocusInWindow();
    }
}
