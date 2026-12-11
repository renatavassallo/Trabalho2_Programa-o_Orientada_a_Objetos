package br.edu.biblioteca.infrastructure.swing;

import br.edu.biblioteca.adapters.controllers.MultaController;
import br.edu.biblioteca.application.dto.UsuarioResponse;
import br.edu.biblioteca.infrastructure.swing.componentes.BotaoTema;
import br.edu.biblioteca.infrastructure.swing.componentes.Componentes;
import br.edu.biblioteca.infrastructure.swing.componentes.Feedback;
import br.edu.biblioteca.infrastructure.swing.componentes.Formulario;
import br.edu.biblioteca.infrastructure.swing.componentes.Tarefas;
import br.edu.biblioteca.infrastructure.swing.componentes.Tema;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;

/**
 * Área administrativa para registro de pagamentos de multas.
 * Utiliza os componentes visuais compartilhados da aplicação.
 */
public class TelaMultas extends JPanel {

    private final MultaController controller;
    private final UsuarioResponse administrador;

    private final JTextField campoMatricula =
            Componentes.campoTexto(22);

    private final BotaoTema botaoQuitar =
            new BotaoTema("Quitar multas",
                    BotaoTema.Estilo.PRIMARIO);

    private final Feedback feedback = new Feedback();

    /**
     * Cria a tela administrativa de gestão de multas.
     *
     * @param controller controlador responsável pelos pagamentos
     * @param administrador administrador autenticado
     */
    public TelaMultas(MultaController controller,
                      UsuarioResponse administrador) {

        super(new BorderLayout(0, 20));

        this.controller = controller;
        this.administrador = administrador;

        setBackground(Tema.FUNDO);

        JPanel topo = new JPanel(new BorderLayout(0, 18));
        topo.setOpaque(false);

        topo.add(Componentes.cabecalho(
                "Gestão de multas",
                "Registre a quitação das multas pendentes dos usuários."),
                BorderLayout.NORTH);

        topo.add(montarFormulario(), BorderLayout.CENTER);

        add(topo, BorderLayout.NORTH);

        botaoQuitar.addActionListener(e -> quitar());

        Componentes.aoPressionarEnter(
                this::quitar, campoMatricula);
    }

    private JPanel montarFormulario() {

        Formulario formulario = new Formulario();

        formulario.adicionarCampo(
                "Matrícula do usuário", campoMatricula);

        JPanel acoes = new JPanel(new BorderLayout(16, 0));
        acoes.setOpaque(false);

        acoes.add(feedback, BorderLayout.CENTER);
        acoes.add(botaoQuitar, BorderLayout.EAST);

        formulario.adicionarLinha(acoes, 12, 1);

        JPanel cartao = Componentes.cartao();
        cartao.setLayout(new BorderLayout());
        cartao.add(formulario, BorderLayout.CENTER);

        return cartao;
    }

    private void quitar() {

        if (!botaoQuitar.isEnabled()) {
            return;
        }

        feedback.limpar();

        String matricula = campoMatricula.getText().trim();

        if (matricula.isBlank()) {
            feedback.erro("Informe a matrícula do usuário.");
            campoMatricula.requestFocusInWindow();
            return;
        }

        int confirmacao = JOptionPane.showConfirmDialog(
                this,
                "Confirma a quitação integral das multas de "
                        + matricula + "?",
                "Confirmar pagamento",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacao != JOptionPane.YES_OPTION) {
            return;
        }

        Tarefas.executar(
                this,
                () -> controller.quitar(
                        administrador.matricula(), matricula),
                resultado -> {

                    if (resultado.sucesso()) {
                        campoMatricula.setText("");
                        feedback.sucesso(resultado.mensagem());
                    } else {
                        feedback.erro(resultado.mensagem());
                    }

                    campoMatricula.requestFocusInWindow();

                },
                botaoQuitar
        );
    }
}