
package biblioteca.interfacegrafica;

import biblioteca.servico.SistemaServico;
import biblioteca.domain.modelo.Administrador;
import biblioteca.domain.modelo.Aluno;
import biblioteca.domain.modelo.Pessoa;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

/**
 * Tela de autenticação dos usuários da biblioteca.
 *
 * Utiliza o SistemaServico para validar as credenciais
 * com BCrypt e iniciar uma sessão autorizada.
 */
public class TelaLogin extends JFrame {

    /**
     * Cria a tela de login para o perfil selecionado.
     *
     * @param isAdmin true para administrador;
     *                false para aluno
     */
    public TelaLogin(boolean isAdmin) {

        setTitle(isAdmin ? "Login - Administrador" : "Login - Aluno");
        setSize(300, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new GridLayout(4, 1, 10, 10));

        JPanel painelMat = new JPanel(new FlowLayout());
        painelMat.add(new JLabel("Matrícula:"));

        JTextField campoMatricula = new JTextField(15);
        painelMat.add(campoMatricula);

        JPanel painelSenha = new JPanel(new FlowLayout());
        painelSenha.add(new JLabel("Senha:"));

        JPasswordField campoSenha = new JPasswordField(15);
        painelSenha.add(campoSenha);

        JButton botaoEntrar = new JButton("Entrar");
        JButton botaoVoltar = new JButton("Voltar");

        add(painelMat);
        add(painelSenha);
        add(botaoEntrar);
        add(botaoVoltar);

        botaoVoltar.addActionListener(e -> {
            SistemaServico.getInstancia().encerrarSessao();
            dispose();
            new TelaBiblioteca();
        });

        botaoEntrar.addActionListener(e -> {

            String matricula = campoMatricula.getText().trim();

            char[] senhaChars = campoSenha.getPassword();
            String senha = new String(senhaChars);

            Arrays.fill(senhaChars, '\0');
            campoSenha.setText("");

            SistemaServico sistema = SistemaServico.getInstancia();

            Pessoa usuario = sistema.iniciarSessao(
                    matricula,
                    senha,
                    isAdmin
            );

            if (usuario == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Matrícula, senha ou perfil inválidos!",
                        "Falha na autenticação",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            if (usuario instanceof Administrador) {
                dispose();
                new TelaAdministrador((Administrador) usuario);

            } else if (usuario instanceof Aluno) {
                dispose();
                new TelaUsuario((Aluno) usuario);

            } else {
                sistema.encerrarSessao();

                JOptionPane.showMessageDialog(
                        this,
                        "Perfil não autorizado.",
                        "Acesso negado",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        setVisible(true);
    }
}
