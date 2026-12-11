package biblioteca.interfacegrafica;

import biblioteca.servico.SistemaServico;
import biblioteca.domain.excecao.ValidacaoException;
import biblioteca.domain.modelo.Livro;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class TelaLivros extends JFrame {

    private JTextField campoCodigo;
    private JTextField campoTitulo;
    private JTextField campoAutor;

    public TelaLivros() {
        setTitle("Cadastro de Livros - Área Restrita");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel painelCadastro = new JPanel(new GridLayout(4, 2, 10, 10));
        painelCadastro.setBorder(BorderFactory.createTitledBorder("Novo Livro"));

        campoCodigo = new JTextField();
        campoTitulo = new JTextField();
        campoAutor = new JTextField();
        JButton botaoCadastrar = new JButton("Salvar Livro");

        painelCadastro.add(new JLabel("Código:"));
        painelCadastro.add(campoCodigo);
        painelCadastro.add(new JLabel("Título:"));
        painelCadastro.add(campoTitulo);
        painelCadastro.add(new JLabel("Autor:"));
        painelCadastro.add(campoAutor);
        painelCadastro.add(new JLabel(""));
        painelCadastro.add(botaoCadastrar);

        add(painelCadastro, BorderLayout.CENTER);

        botaoCadastrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int codigo = Integer.parseInt(campoCodigo.getText());
                    String titulo = campoTitulo.getText();
                    String autor = campoAutor.getText();

                    Livro livro = new Livro(codigo, titulo, autor);
                    
                    SistemaServico.getInstancia().cadastrarLivro(livro);
                    
                    JOptionPane.showMessageDialog(null, "Livro cadastrado com sucesso!");
                    dispose();
                    
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "O código deve ser um número inteiro.");
                } catch (ValidacaoException ex) {
                    JOptionPane.showMessageDialog(null, "Erro: " + ex.getMessage());
                }
            }
        });

        setVisible(true);
    }
}