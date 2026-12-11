package biblioteca.interfacegrafica;

import biblioteca.servico.SistemaServico;
import biblioteca.domain.excecao.ValidacaoException;
import biblioteca.domain.modelo.Livro;
import biblioteca.domain.modelo.Pessoa;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class TelaUsuario extends JFrame {

    public TelaUsuario(Pessoa usuario) {
        setTitle("Área do Usuário - " + usuario.getNome());
        setSize(450, 400); // Altura ajustada
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel titulo = new JLabel("Bem-vindo, " + usuario.getNome(), SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 22));

        JButton botaoSolicitarEmprestimo = new JButton("Solicitar Empréstimo");
        JButton botaoMeusLivros = new JButton("Meus Livros");
        JButton botaoListarAcervo = new JButton("Listar Acervo (Ordem Alfabética)");
        JButton botaoSair = new JButton("Sair / Logout");

        JPanel painelBotoes = new JPanel(new GridLayout(4, 1, 10, 10));
        painelBotoes.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));

        painelBotoes.add(botaoSolicitarEmprestimo);
        painelBotoes.add(botaoMeusLivros);
        painelBotoes.add(botaoListarAcervo);
        painelBotoes.add(botaoSair);

        JPanel painelRodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painelRodape.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 20));

        if (usuario.getMultaAcumulada() > 0) {
            JLabel labelMulta = new JLabel(String.format("Multa Pendente: R$ %.2f", usuario.getMultaAcumulada()));
            labelMulta.setFont(new Font("Arial", Font.BOLD, 14));
            labelMulta.setForeground(Color.RED);
            painelRodape.add(labelMulta);
        }

        setLayout(new BorderLayout());
        add(titulo, BorderLayout.NORTH);
        add(painelBotoes, BorderLayout.CENTER);
        add(painelRodape, BorderLayout.SOUTH);

        botaoSolicitarEmprestimo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (usuario.getMultaAcumulada() > 0) {
                    JOptionPane.showMessageDialog(null,
                            "Você possui multas pendentes. Pague no balcão antes de solicitar novos livros.",
                            "Acesso Bloqueado", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String termo = JOptionPane.showInputDialog("Digite o Código ou Título do livro desejado:");
                if (termo != null && !termo.trim().isEmpty()) {
                    try {
                        SistemaServico.getInstancia().solicitarEmprestimo(termo, usuario);
                        JOptionPane.showMessageDialog(null, "Solicitação enviada ao Administrador!");
                    } catch (ValidacaoException ex) {
                        JOptionPane.showMessageDialog(null, ex.getMessage());
                    }
                }
            }
        });

        botaoMeusLivros.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                List<Livro> meusLivros = SistemaServico.getInstancia()
                        .getLivrosEmprestadosPorUsuario(usuario.getMatricula());

                if (meusLivros.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Lista vazia. Você não possui livros alugados no momento.");
                } else {
                    StringBuilder sb = new StringBuilder("Meus Livros Alugados:\n\n");
                    for (Livro l : meusLivros) {
                        sb.append("- ").append(l.getTitulo())
                                .append(" (Código: ").append(l.getCodigo()).append(")\n");
                    }

                    sb.append("\n* Lembrete: Você possui limite de ").append(usuario.getDiasEmprestimo())
                            .append(" dias para devolução.");

                    JOptionPane.showMessageDialog(null, sb.toString());
                }
            }
        });

        botaoListarAcervo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exibirListagemAcervo();
            }
        });

        botaoSair.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new TelaBiblioteca();
            }
        });

        setVisible(true);
    }

    private void exibirListagemAcervo() {
        List<Livro> livros = SistemaServico.getInstancia().listarAcervoOrdenado();

        if (livros.isEmpty()) {
            JOptionPane.showMessageDialog(null, "O acervo da biblioteca está vazio no momento.");
            return;
        }

        StringBuilder sb = new StringBuilder("Acervo de Livros (Ordem Alfabética):\n\n");
        for (Livro l : livros) {
            String status = l.isDisponivel() ? "Disponível" : "Emprestado";
            sb.append("Título: ").append(l.getTitulo())
                    .append(" | Autor: ").append(l.getAutor())
                    .append(" | Código: ").append(l.getCodigo())
                    .append(" | Status: ").append(status).append("\n");
        }

        JTextArea areaTexto = new JTextArea(sb.toString());
        areaTexto.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(areaTexto);
        scrollPane.setPreferredSize(new Dimension(400, 300));

        JOptionPane.showMessageDialog(null, scrollPane, "Acervo Completo", JOptionPane.INFORMATION_MESSAGE);
    }
}