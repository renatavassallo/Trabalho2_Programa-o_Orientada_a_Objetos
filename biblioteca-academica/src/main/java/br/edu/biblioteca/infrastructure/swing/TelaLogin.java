package br.edu.biblioteca.infrastructure.swing;

import br.edu.biblioteca.adapters.controllers.LoginController;
import br.edu.biblioteca.application.dto.UsuarioResponse;
import br.edu.biblioteca.infrastructure.swing.componentes.BotaoTema;
import br.edu.biblioteca.infrastructure.swing.componentes.Componentes;
import br.edu.biblioteca.infrastructure.swing.componentes.Feedback;
import br.edu.biblioteca.infrastructure.swing.componentes.Formulario;
import br.edu.biblioteca.infrastructure.swing.componentes.Tarefas;
import br.edu.biblioteca.infrastructure.swing.componentes.Tema;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.util.Arrays;
import java.util.function.Consumer;

/**
 * Tela de entrada do sistema. Pede matrícula e senha e, se forem válidas, entrega o usuário
 * autenticado a quem abriu a tela.
 */
public class TelaLogin extends JFrame {

    private final LoginController controller;
    private final Consumer<UsuarioResponse> aoAutenticar;

    private final JTextField campoMatricula = Componentes.campoTexto(22);
    private final JPasswordField campoSenha = Componentes.campoSenha(22);
    private final Feedback feedback = new Feedback();
    private final BotaoTema botaoEntrar = new BotaoTema("Entrar", BotaoTema.Estilo.PRIMARIO);

    /**
     * Monta a tela de login e registra os eventos de entrada.
     *
     * @param controller   controlador que valida as credenciais
     * @param aoAutenticar ação executada, com o usuário autenticado, quando o acesso é liberado
     */
    public TelaLogin(LoginController controller, Consumer<UsuarioResponse> aoAutenticar) {
        super("Biblioteca Acadêmica - Entrar");
        this.controller = controller;
        this.aoAutenticar = aoAutenticar;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(460, 560));
        setSize(520, 620);
        setLocationRelativeTo(null);

        JPanel fundo = new JPanel(new GridBagLayout());
        fundo.setBackground(Tema.FUNDO);
        fundo.add(montarCartao());
        setContentPane(fundo);
        getRootPane().setDefaultButton(botaoEntrar);

        botaoEntrar.addActionListener(e -> entrar());
        Componentes.aoPressionarEnter(this::entrar, campoMatricula, campoSenha);
    }

    private JPanel montarCartao() {
        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Matrícula", campoMatricula);
        formulario.adicionarCampo("Senha", campoSenha);
        formulario.adicionarLinha(feedback, 14, 1);
        formulario.adicionarLinha(botaoEntrar, 6, 1);

        JPanel cartao = Componentes.cartao();
        cartao.setLayout(new java.awt.BorderLayout(0, 22));
        cartao.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(Tema.BORDA, 1),
                javax.swing.BorderFactory.createEmptyBorder(32, 34, 30, 34)));
        cartao.add(Componentes.cabecalho("Biblioteca Acadêmica", "Entre com sua matrícula e senha."),
                java.awt.BorderLayout.NORTH);
        cartao.add(formulario, java.awt.BorderLayout.CENTER);
        return cartao;
    }

    private void entrar() {
        feedback.limpar();
        String matricula = campoMatricula.getText();
        char[] senha = campoSenha.getPassword();
        String senhaDigitada = new String(senha);
        Arrays.fill(senha, '\0');

        Tarefas.executar(this, () -> controller.autenticar(matricula, senhaDigitada), resultado -> {
            campoSenha.setText("");
            if (resultado.sucesso()) {
                dispose();
                aoAutenticar.accept(resultado.valor());
            } else {
                feedback.erro(resultado.mensagem());
                campoSenha.requestFocusInWindow();
            }
        }, botaoEntrar);
    }
}
