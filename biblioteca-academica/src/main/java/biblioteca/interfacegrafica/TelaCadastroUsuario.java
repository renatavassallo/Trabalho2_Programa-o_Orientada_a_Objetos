package biblioteca.interfacegrafica;

import biblioteca.servico.SistemaServico;
import biblioteca.domain.modelo.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class TelaCadastroUsuario extends JFrame {

    private JTextField campoMatricula;
    private JTextField campoNome;
    private JPasswordField campoSenha;
    private JComboBox<String> comboTipoPerfil;

    public TelaCadastroUsuario() {
        setTitle("Cadastro de Novo Usuário");
        setSize(350, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel painelFormulario = new JPanel(new GridLayout(5, 2, 10, 10));
        painelFormulario.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        painelFormulario.add(new JLabel("Matrícula:"));
        campoMatricula = new JTextField();
        painelFormulario.add(campoMatricula);

        painelFormulario.add(new JLabel("Nome:"));
        campoNome = new JTextField();
        painelFormulario.add(campoNome);

        painelFormulario.add(new JLabel("Senha:"));
        campoSenha = new JPasswordField();
        painelFormulario.add(campoSenha);

        painelFormulario.add(new JLabel("Perfil:"));
        String[] perfis = {"Aluno", "Professor"};
        comboTipoPerfil = new JComboBox<>(perfis);
        painelFormulario.add(comboTipoPerfil);

        JButton botaoSalvar = new JButton("Cadastrar");
        JButton botaoVoltar = new JButton("Voltar");

        painelFormulario.add(botaoVoltar);
        painelFormulario.add(botaoSalvar);

        add(painelFormulario, BorderLayout.CENTER);

        botaoVoltar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new TelaBiblioteca();
            }
        });

        botaoSalvar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String matricula = (campoMatricula.getText());
                    String nome = campoNome.getText();
                    String senha = new String(campoSenha.getPassword());
                    String tipoSelecionado = (String) comboTipoPerfil.getSelectedItem();

                    if (nome.trim().isEmpty() || senha.trim().isEmpty()) {
                        JOptionPane.showMessageDialog(null, "Nome e Senha não podem estar vazios.");
                        return;
                    }

                    Pessoa novoUsuario;

                    if (tipoSelecionado.equals("Professor")) {
                        novoUsuario = new Professor(matricula, nome, senha);
                    } else {
                        novoUsuario = new Aluno(matricula, nome, senha);
                    }

                    boolean sucesso = SistemaServico.getInstancia().cadastrarUsuario(novoUsuario);

                    if (sucesso) {
                        JOptionPane.showMessageDialog(null, "Usuário cadastrado com sucesso!");
                        dispose();
                        new TelaBiblioteca();
                    } else {
                        JOptionPane.showMessageDialog(null, "Já existe um usuário com essa matrícula!");
                    }

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "A matrícula deve conter apenas números.");
                }
            }
        });

        setVisible(true);
    }
}