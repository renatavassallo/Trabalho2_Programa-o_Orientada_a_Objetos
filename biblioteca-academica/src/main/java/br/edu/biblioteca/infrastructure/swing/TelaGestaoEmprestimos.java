package br.edu.biblioteca.infrastructure.swing;

import br.edu.biblioteca.adapters.controllers.EmprestimoController;
import br.edu.biblioteca.adapters.presenters.MensagemPresenter;
import br.edu.biblioteca.adapters.presenters.Resultado;
import br.edu.biblioteca.application.dto.EmprestimoResponse;
import br.edu.biblioteca.application.dto.UsuarioResponse;
import br.edu.biblioteca.domain.enums.StatusEmprestimo;
import br.edu.biblioteca.infrastructure.swing.componentes.Atualizavel;
import br.edu.biblioteca.infrastructure.swing.componentes.BotaoTema;
import br.edu.biblioteca.infrastructure.swing.componentes.Componentes;
import br.edu.biblioteca.infrastructure.swing.componentes.Feedback;
import br.edu.biblioteca.infrastructure.swing.componentes.Formulario;
import br.edu.biblioteca.infrastructure.swing.componentes.ModeloTabelaEmprestimos;
import br.edu.biblioteca.infrastructure.swing.componentes.Tarefas;
import br.edu.biblioteca.infrastructure.swing.componentes.Tema;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.function.Function;

/**
 * Área do administrador para aprovar ou negar solicitações e registrar devoluções.
 */
public class TelaGestaoEmprestimos extends JPanel implements Atualizavel {

    /** Visões disponíveis, cada uma ligada a uma situação de empréstimo e às ações que ela permite. */
    private enum Visao {
        SOLICITACOES("Solicitações pendentes", StatusEmprestimo.SOLICITADO),
        EM_ANDAMENTO("Empréstimos em andamento", StatusEmprestimo.APROVADO);

        private final String rotulo;
        private final StatusEmprestimo status;

        Visao(String rotulo, StatusEmprestimo status) {
            this.rotulo = rotulo;
            this.status = status;
        }
    }

    private final EmprestimoController controller;
    private final UsuarioResponse administrador;

    private final JComboBox<Visao> campoVisao = Componentes.combo(Visao.values());
    private final ModeloTabelaEmprestimos modelo;
    private final JTable tabela;
    private final JLabel resumo = Componentes.subtitulo(" ");
    private final Feedback feedback = new Feedback();
    private final BotaoTema botaoAtualizar = new BotaoTema("Atualizar", BotaoTema.Estilo.SECUNDARIO);
    private final BotaoTema botaoAprovar = new BotaoTema("Aprovar", BotaoTema.Estilo.PRIMARIO);
    private final BotaoTema botaoNegar = new BotaoTema("Negar", BotaoTema.Estilo.PERIGO);
    private final BotaoTema botaoDevolver = new BotaoTema("Registrar devolução", BotaoTema.Estilo.PRIMARIO);

    /**
     * Monta os componentes da tela e liga os eventos às ações dos controladores.
     *
     * @param controller    controlador de empréstimos
     * @param presenter     tradução das situações para texto
     * @param administrador administrador autenticado, responsável pelas decisões
     */
    public TelaGestaoEmprestimos(EmprestimoController controller, MensagemPresenter presenter,
                                 UsuarioResponse administrador) {
        super(new BorderLayout(0, 20));
        this.controller = controller;
        this.administrador = administrador;
        this.modelo = new ModeloTabelaEmprestimos(presenter, true);
        this.tabela = Componentes.tabela(modelo);
        setBackground(Tema.FUNDO);
        Componentes.definirRotulos(campoVisao, visao -> visao.rotulo);
        Componentes.definirLarguras(tabela, 50, 220, 300, 130, 110, 90);

        JPanel topo = new JPanel(new BorderLayout(0, 18));
        topo.setOpaque(false);
        topo.add(Componentes.cabecalho("Empréstimos",
                "Aprove ou negue solicitações e registre as devoluções."), BorderLayout.NORTH);
        topo.add(montarFiltro(), BorderLayout.CENTER);

        add(topo, BorderLayout.NORTH);
        add(montarResultados(), BorderLayout.CENTER);

        campoVisao.addActionListener(e -> atualizar());
        botaoAtualizar.addActionListener(e -> atualizar());
        tabela.getSelectionModel().addListSelectionListener(e -> atualizarBotoes());
        botaoAprovar.addActionListener(e -> executarAcao(
                selecionado -> controller.aprovar(administrador.matricula(), selecionado.id())));
        botaoNegar.addActionListener(e -> negar());
        botaoDevolver.addActionListener(e -> executarAcao(
                selecionado -> controller.devolver(administrador.matricula(), selecionado.id())));
        atualizarBotoes();
    }

    @Override
    public void atualizar() {
        Visao visao = (Visao) campoVisao.getSelectedItem();
        Tarefas.executar(this,
                () -> controller.listarPorStatus(administrador.matricula(), visao.status),
                resultado -> {
                    if (resultado.sucesso()) {
                        modelo.setEmprestimos(resultado.valor());
                        resumo.setText(resultado.mensagem());
                    } else {
                        feedback.erro(resultado.mensagem());
                    }
                    atualizarBotoes();
                }, botaoAtualizar);
    }

    private JPanel montarFiltro() {
        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Exibir", campoVisao);

        JPanel botao = new JPanel(new BorderLayout());
        botao.setOpaque(false);
        botao.add(botaoAtualizar, BorderLayout.SOUTH);

        JPanel cartao = Componentes.cartao();
        cartao.setLayout(new BorderLayout(18, 0));
        cartao.add(formulario, BorderLayout.CENTER);
        cartao.add(botao, BorderLayout.EAST);
        return cartao;
    }

    private JPanel montarResultados() {
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botoes.setOpaque(false);
        botoes.add(botaoNegar);
        botoes.add(botaoAprovar);
        botoes.add(botaoDevolver);

        JPanel acoes = new JPanel(new BorderLayout(16, 0));
        acoes.setOpaque(false);
        acoes.add(feedback, BorderLayout.CENTER);
        acoes.add(botoes, BorderLayout.EAST);

        JPanel rodape = new JPanel(new BorderLayout(0, 8));
        rodape.setOpaque(false);
        rodape.add(resumo, BorderLayout.NORTH);
        rodape.add(acoes, BorderLayout.CENTER);

        JPanel painel = new JPanel(new BorderLayout(0, 12));
        painel.setOpaque(false);
        painel.add(Componentes.rolagem(tabela), BorderLayout.CENTER);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }

    private void negar() {
        EmprestimoResponse selecionado = emprestimoSelecionado();
        if (selecionado == null) {
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(this,
                "Negar a solicitação de \"" + selecionado.tituloLivro() + "\" feita por "
                        + selecionado.nomeUsuario() + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (resposta == JOptionPane.YES_OPTION) {
            executarAcao(emprestimo -> controller.negar(administrador.matricula(), emprestimo.id()));
        }
    }

    private void executarAcao(Function<EmprestimoResponse, Resultado<?>> acao) {
        EmprestimoResponse selecionado = emprestimoSelecionado();
        if (selecionado == null) {
            return;
        }
        feedback.limpar();
        Tarefas.executar(this, () -> acao.apply(selecionado), resultado -> {
            if (resultado.sucesso()) {
                atualizar();
                feedback.sucesso(resultado.mensagem());
            } else {
                feedback.erro(resultado.mensagem());
            }
        }, botaoAprovar, botaoNegar, botaoDevolver);
    }

    private EmprestimoResponse emprestimoSelecionado() {
        int linha = Componentes.linhaSelecionadaNoModelo(tabela);
        return linha < 0 ? null : modelo.emprestimoEm(linha);
    }

    private void atualizarBotoes() {
        boolean solicitacoes = campoVisao.getSelectedItem() == Visao.SOLICITACOES;
        boolean haSelecao = emprestimoSelecionado() != null;
        botaoAprovar.setVisible(solicitacoes);
        botaoNegar.setVisible(solicitacoes);
        botaoDevolver.setVisible(!solicitacoes);
        botaoAprovar.setEnabled(haSelecao);
        botaoNegar.setEnabled(haSelecao);
        botaoDevolver.setEnabled(haSelecao);
    }
}
