
package biblioteca.interfacegrafica;

import biblioteca.servico.SistemaServico;
import biblioteca.domain.modelo.Administrador;
import biblioteca.domain.modelo.Livro;
import biblioteca.domain.modelo.SolicitacaoEmprestimo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Tela administrativa do sistema de biblioteca.
 *
 * Permite cadastrar livros, aprovar ou negar empréstimos,
 * registrar devoluções, calcular multas e consultar o acervo.
 *
 * As operações administrativas são protegidas pelo
 * SistemaServico e exigem uma sessão de administrador.
 */
public class TelaAdministrador extends JFrame {

    /**
     * Inicializa a interface do administrador.
     *
     * @param admin administrador autenticado
     */
    public TelaAdministrador(Administrador admin) {

        setTitle("Área do Admin - " + admin.getNome());
        setSize(450, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel titulo = new JLabel(
                "Área do Administrador",
                SwingConstants.CENTER
        );

        titulo.setFont(new Font("Arial", Font.BOLD, 22));

        JButton botaoCadastrarLivro =
                new JButton("Cadastrar Livro");

        JButton botaoAprovar =
                new JButton("Aprovar Empréstimos Pendentes");

        JButton botaoDevolucao =
                new JButton("Registrar Devoluções / Multas");

        JButton botaoListarAcervo =
                new JButton("Listar Acervo");

        JButton botaoSair =
                new JButton("Sair / Logout");

        JPanel painelBotoes =
                new JPanel(new GridLayout(5, 1, 10, 10));

        painelBotoes.setBorder(
                BorderFactory.createEmptyBorder(30, 60, 30, 60)
        );

        painelBotoes.add(botaoCadastrarLivro);
        painelBotoes.add(botaoAprovar);
        painelBotoes.add(botaoDevolucao);
        painelBotoes.add(botaoListarAcervo);
        painelBotoes.add(botaoSair);

        setLayout(new BorderLayout());
        add(titulo, BorderLayout.NORTH);
        add(painelBotoes, BorderLayout.CENTER);

        // Cadastro de livros
        botaoCadastrarLivro.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                new TelaLivros();
            }
        });

        // Aprovação ou recusa de empréstimos
        botaoAprovar.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                List<SolicitacaoEmprestimo> pendentes =
                        SistemaServico.getInstancia()
                                .getSolicitacoesPendentes();

                if (pendentes.isEmpty()) {
                    JOptionPane.showMessageDialog(
                            TelaAdministrador.this,
                            "Nenhuma solicitação pendente."
                    );
                    return;
                }

                for (SolicitacaoEmprestimo s : pendentes) {

                    int resposta = JOptionPane.showConfirmDialog(
                            TelaAdministrador.this,
                            "Aluno: " + s.getUsuario().getNome()
                                    + "\nQuer o livro: "
                                    + s.getLivro().getTitulo()
                                    + "\nAprovar?",
                            "Aprovar Empréstimo",
                            JOptionPane.YES_NO_OPTION
                    );

                    if (resposta == JOptionPane.CLOSED_OPTION) {
                        continue;
                    }

                    try {

                        if (resposta == JOptionPane.YES_OPTION) {

                            SistemaServico.getInstancia()
                                    .aprovarSolicitacao(s);

                            JOptionPane.showMessageDialog(
                                    TelaAdministrador.this,
                                    "Aprovado!"
                            );

                        } else {

                            SistemaServico.getInstancia()
                                    .negarSolicitacao(s);

                            JOptionPane.showMessageDialog(
                                    TelaAdministrador.this,
                                    "Negado!"
                            );
                        }

                    } catch (SecurityException ex) {

                        exibirAcessoNegado(ex);
                        return;
                    }
                }
            }
        });

        // Consulta do acervo
        botaoListarAcervo.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                exibirListagemAcervo();
            }
        });

        // Encerramento seguro da sessão administrativa
        botaoSair.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                SistemaServico.getInstancia().encerrarSessao();

                dispose();

                new TelaBiblioteca();
            }
        });

        // Registro de devoluções e multas
        botaoDevolucao.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                List<SolicitacaoEmprestimo> ativos =
                        SistemaServico.getInstancia()
                                .getEmprestimosAtivos();

                if (ativos.isEmpty()) {

                    JOptionPane.showMessageDialog(
                            TelaAdministrador.this,
                            "Não há livros emprestados no momento."
                    );

                    return;
                }

                for (SolicitacaoEmprestimo s : ativos) {

                    int resposta = JOptionPane.showConfirmDialog(
                            TelaAdministrador.this,
                            "O usuário '"
                                    + s.getUsuario().getNome()
                                    + "' está devolvendo o livro '"
                                    + s.getLivro().getTitulo()
                                    + "'?",
                            "Registrar Devolução",
                            JOptionPane.YES_NO_OPTION
                    );

                    if (resposta != JOptionPane.YES_OPTION) {
                        continue;
                    }

                    String diasAtrasoStr =
                            JOptionPane.showInputDialog(
                                    TelaAdministrador.this,
                                    "Quantos dias de atraso? "
                                            + "(Digite 0 se devolvido no prazo)"
                            );

                    if (diasAtrasoStr == null
                            || diasAtrasoStr.trim().isEmpty()) {
                        continue;
                    }

                    try {

                        int diasAtraso =
                                Integer.parseInt(diasAtrasoStr.trim());

                        if (diasAtraso < 0) {
                            JOptionPane.showMessageDialog(
                                    TelaAdministrador.this,
                                    "Os dias de atraso não podem ser negativos."
                            );
                            continue;
                        }

                        double valorMulta =
                                SistemaServico.getInstancia()
                                        .realizarDevolucao(s, diasAtraso);

                        if (valorMulta > 0) {

                            JOptionPane.showMessageDialog(
                                    TelaAdministrador.this,
                                    "Devolução registrada!"
                                            + "\nUsuário possui MULTA de: R$ "
                                            + String.format("%.2f", valorMulta),
                                    "Multa Gerada",
                                    JOptionPane.WARNING_MESSAGE
                            );

                        } else {

                            JOptionPane.showMessageDialog(
                                    TelaAdministrador.this,
                                    "Devolução registrada sem multas."
                            );
                        }

                    } catch (NumberFormatException ex) {

                        JOptionPane.showMessageDialog(
                                TelaAdministrador.this,
                                "Digite um número inteiro válido "
                                        + "para os dias de atraso."
                        );

                    } catch (SecurityException ex) {

                        exibirAcessoNegado(ex);
                        return;
                    }
                }
            }
        });

        setVisible(true);
    }

    /**
     * Exibe uma mensagem quando uma operação administrativa
     * é executada sem autorização.
     *
     * @param ex exceção de segurança
     */
    private void exibirAcessoNegado(SecurityException ex) {

        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Acesso negado",
                JOptionPane.ERROR_MESSAGE
        );
    }

    /**
     * Exibe a lista de livros do acervo,
     * incluindo título, autor, código e disponibilidade.
     */
    private void exibirListagemAcervo() {

        List<Livro> livros =
                SistemaServico.getInstancia()
                        .listarAcervoOrdenado();

        if (livros.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Nenhum livro cadastrado no acervo."
            );

            return;
        }

        StringBuilder sb =
                new StringBuilder("Acervo de Livros:\n\n");

        for (Livro l : livros) {

            String status =
                    l.isDisponivel() ? "Disponível" : "Emprestado";

            sb.append("Título: ")
                    .append(l.getTitulo())
                    .append(" | Autor: ")
                    .append(l.getAutor())
                    .append(" | Código: ")
                    .append(l.getCodigo())
                    .append(" | Status: ")
                    .append(status)
                    .append("\n");
        }

        JTextArea areaTexto =
                new JTextArea(sb.toString());

        areaTexto.setEditable(false);

        JScrollPane scrollPane =
                new JScrollPane(areaTexto);

        scrollPane.setPreferredSize(
                new Dimension(400, 300)
        );

        JOptionPane.showMessageDialog(
                this,
                scrollPane,
                "Acervo Completo",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
