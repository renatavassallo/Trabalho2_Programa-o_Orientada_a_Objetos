package br.edu.biblioteca.infrastructure.swing;

import br.edu.biblioteca.adapters.controllers.EmprestimoController;
import br.edu.biblioteca.adapters.controllers.LivroController;
import br.edu.biblioteca.adapters.presenters.MensagemPresenter;
import br.edu.biblioteca.application.dto.FiltroDisponibilidade;
import br.edu.biblioteca.application.dto.LivroResponse;
import br.edu.biblioteca.application.dto.UsuarioResponse;
import br.edu.biblioteca.infrastructure.swing.componentes.Atualizavel;
import br.edu.biblioteca.infrastructure.swing.componentes.BotaoTema;
import br.edu.biblioteca.infrastructure.swing.componentes.Componentes;
import br.edu.biblioteca.infrastructure.swing.componentes.Feedback;
import br.edu.biblioteca.infrastructure.swing.componentes.Formulario;
import br.edu.biblioteca.infrastructure.swing.componentes.ModeloTabelaLivros;
import br.edu.biblioteca.infrastructure.swing.componentes.Tarefas;
import br.edu.biblioteca.infrastructure.swing.componentes.Tema;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;

/**
 * Catálogo de livros para usuários: pesquisa por título e situação, e solicitação de empréstimo
 * do livro selecionado.
 */
public class TelaBiblioteca extends JPanel implements Atualizavel {

    private final LivroController livroController;
    private final EmprestimoController emprestimoController;
    private final UsuarioResponse usuario;

    private final JTextField campoTitulo = Componentes.campoTexto(24);
    private final JComboBox<FiltroDisponibilidade> filtro = Componentes.combo(FiltroDisponibilidade.values());
    private final BotaoTema botaoPesquisar = new BotaoTema("Pesquisar", BotaoTema.Estilo.PRIMARIO);
    private final BotaoTema botaoSolicitar = new BotaoTema("Solicitar empréstimo", BotaoTema.Estilo.PRIMARIO);
    private final Feedback feedback = new Feedback();
    private final ModeloTabelaLivros modelo = new ModeloTabelaLivros();
    private final JTable tabela = Componentes.tabela(modelo);
    private final JLabel resumo = Componentes.subtitulo(" ");

    /**
     * Monta os componentes da tela e liga os eventos às ações dos controladores.
     *
     * @param livroController      controlador de pesquisa de livros
     * @param emprestimoController controlador de solicitações de empréstimo
     * @param presenter            tradução dos filtros para texto
     * @param usuario              usuário autenticado, em nome de quem as solicitações são feitas
     */
    public TelaBiblioteca(LivroController livroController, EmprestimoController emprestimoController,
                          MensagemPresenter presenter, UsuarioResponse usuario) {
        super(new BorderLayout(0, 20));
        this.livroController = livroController;
        this.emprestimoController = emprestimoController;
        this.usuario = usuario;
        setBackground(Tema.FUNDO);
        Componentes.definirRotulos(filtro, presenter::rotulo);
        Componentes.definirLarguras(tabela, 90, 420, 260, 130);

        JPanel topo = new JPanel(new BorderLayout(0, 18));
        topo.setOpaque(false);
        topo.add(Componentes.cabecalho("Catálogo de livros",
                "Pesquise no acervo e solicite o empréstimo do livro desejado."), BorderLayout.NORTH);
        topo.add(montarPesquisa(), BorderLayout.CENTER);

        add(topo, BorderLayout.NORTH);
        add(montarResultados(), BorderLayout.CENTER);

        botaoSolicitar.setEnabled(false);
        botaoPesquisar.addActionListener(e -> pesquisar());
        botaoSolicitar.addActionListener(e -> solicitar());
        Componentes.aoPressionarEnter(this::pesquisar, campoTitulo);
        filtro.addActionListener(e -> pesquisar());
        tabela.getSelectionModel().addListSelectionListener(e -> atualizarBotaoSolicitar());
    }

    @Override
    public void atualizar() {
        pesquisar();
    }

    private JPanel montarPesquisa() {
        Formulario formulario = new Formulario();
        formulario.adicionarLinhaDeCampos(
                new String[]{"Título", "Situação"},
                new JComponent[]{campoTitulo, filtro},
                new double[]{1.0, 0.35});

        JPanel cartao = Componentes.cartao();
        cartao.setLayout(new BorderLayout(18, 0));
        cartao.add(formulario, BorderLayout.CENTER);

        JPanel botao = new JPanel(new BorderLayout());
        botao.setOpaque(false);
        botao.add(botaoPesquisar, BorderLayout.SOUTH);
        cartao.add(botao, BorderLayout.EAST);
        return cartao;
    }

    private JPanel montarResultados() {
        JPanel acoes = new JPanel(new BorderLayout(16, 0));
        acoes.setOpaque(false);
        acoes.add(feedback, BorderLayout.CENTER);
        acoes.add(botaoSolicitar, BorderLayout.EAST);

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

    private void pesquisar() {
        FiltroDisponibilidade filtroEscolhido = (FiltroDisponibilidade) filtro.getSelectedItem();
        String titulo = campoTitulo.getText();

        Tarefas.executar(this, () -> livroController.buscar(titulo, filtroEscolhido), resultado -> {
            if (resultado.sucesso()) {
                modelo.setLivros(resultado.valor());
                resumo.setText(resultado.mensagem());
            } else {
                feedback.erro(resultado.mensagem());
            }
        }, botaoPesquisar);
    }

    private void solicitar() {
        LivroResponse livro = livroSelecionado();
        if (livro == null) {
            return;
        }
        feedback.limpar();
        Tarefas.executar(this,
                () -> emprestimoController.solicitar(usuario.matricula(), livro.codigo()),
                resultado -> {
                    if (resultado.sucesso()) {
                        feedback.sucesso(resultado.mensagem());
                    } else {
                        feedback.erro(resultado.mensagem());
                    }
                    atualizarBotaoSolicitar();
                }, botaoSolicitar);
    }

    private LivroResponse livroSelecionado() {
        int linha = Componentes.linhaSelecionadaNoModelo(tabela);
        return linha < 0 ? null : modelo.livroEm(linha);
    }

    private void atualizarBotaoSolicitar() {
        LivroResponse livro = livroSelecionado();
        botaoSolicitar.setEnabled(livro != null && livro.disponivel());
    }
}
