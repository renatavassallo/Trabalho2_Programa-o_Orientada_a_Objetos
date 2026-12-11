package biblioteca.interfacegrafica; 

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class TelaBiblioteca extends JFrame {

    public TelaBiblioteca() {
        setTitle("Sistema da Biblioteca");
        setSize(450, 400); // Aumentei um pouco a altura para caber o novo botão
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel titulo = new JLabel("Sistema da Biblioteca", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 24));
        JLabel textoAcesso = new JLabel("Escolha uma opção", SwingConstants.CENTER);

        JButton botaoAdministrador = new JButton("Entrar como Administrador");
        JButton botaoAluno = new JButton("Entrar como Aluno");
        
       
        JButton botaoCadastrar = new JButton("Cadastrar Novo Usuário");

        JPanel painelBotoes = new JPanel(new GridLayout(3, 1, 15, 15));
        painelBotoes.setBorder(BorderFactory.createEmptyBorder(30, 70, 30, 70));
        
        painelBotoes.add(botaoAdministrador);
        painelBotoes.add(botaoAluno);
        painelBotoes.add(botaoCadastrar);

        setLayout(new BorderLayout());
        JPanel painelSuperior = new JPanel(new GridLayout(2, 1));
        painelSuperior.add(titulo);
        painelSuperior.add(textoAcesso);
        add(painelSuperior, BorderLayout.NORTH);
        add(painelBotoes, BorderLayout.CENTER);

        botaoAdministrador.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose(); 
                new TelaLogin(true); 
            }
        });

        botaoAluno.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose(); 
                new TelaLogin(false); 
            }
        });

        botaoCadastrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new TelaCadastroUsuario(); //
            }
        });

        setVisible(true);
    }
}