package br.edu.biblioteca.infrastructure.swing;

import br.edu.biblioteca.adapters.controllers.LivroController;
import br.edu.biblioteca.application.dto.UsuarioResponse;
import br.edu.biblioteca.infrastructure.swing.componentes.Atualizavel;
import br.edu.biblioteca.infrastructure.swing.componentes.BotaoTema;
import br.edu.biblioteca.infrastructure.swing.componentes.Componentes;
import br.edu.biblioteca.infrastructure.swing.componentes.Feedback;
import br.edu.biblioteca.infrastructure.swing.componentes.Formulario;
import br.edu.biblioteca.infrastructure.swing.componentes.ModeloTabelaLivros;
import br.edu.biblioteca.infrastructure.swing.componentes.Tarefas;
import br.edu.biblioteca.infrastructure.swing.componentes.Tema;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;

/**
 * Área do administrador para cadastrar livros e acompanhar o acervo.
 */
public class TelaLivros extends JPanel implements Atualizavel {

    private final LivroController controller;
    private final UsuarioResponse administrador;

    private final JTextField campoCodigo = Componentes.campoTexto(5);
    private final JTextField campoTitulo = Componentes.campoTexto(18);
    private final JTextField campoAutor = Componentes.campoTexto(14);
    private final BotaoTema botaoCadastrar = new BotaoTema("Cadastrar livro", BotaoTema.Estilo.PRIMARIO);
    private final Feedback feedback = new Feedback();
    private final ModeloTabelaLivros modelo = new ModeloTabelaLivros();
    private final JLabel resumo = Componentes.subtitulo(" ");

    /**
     * Monta os componentes da tela e liga os eventos às ações dos controladores.
     *
     * @param controller    controlador de livros
     * @param administrador administrador autenticado, responsável pelos cadastros
     */
    public TelaLivros(LivroController controller, UsuarioResponse administrador) {
        super(new BorderLayout(0, 20));
        this.controller = controller;
        this.administrador = administrador;
        setBackground(Tema.FUNDO);

        JPanel topo = new JPanel(new BorderLayout(0, 18));
        topo.setOpaque(false);
        topo.add(Componentes.cabecalho("Acervo de livros", "Cadastre novos livros e acompanhe o acervo."),
                BorderLayout.NORTH);
        topo.add(montarFormulario(), BorderLayout.CENTER);

        add(topo, BorderLayout.NORTH);
        add(montarTabela(), BorderLayout.CENTER);

        botaoCadastrar.addActionListener(e -> cadastrar());
        Componentes.aoPressionarEnter(this::cadastrar, campoCodigo, campoTitulo, campoAutor);
    }

    @Override
    public void atualizar() {
        Tarefas.executar(this, controller::listar, resultado -> {
            if (resultado.sucesso()) {
                modelo.setLivros(resultado.valor());
                resumo.setText(resultado.mensagem());
            } else {
                feedback.erro(resultado.mensagem());
            }
        });
    }

    private JPanel montarFormulario() {
        Formulario formulario = new Formulario();
        formulario.adicionarLinhaDeCampos(
                new String[]{"Código", "Título", "Autor"},
                new javax.swing.JComponent[]{campoCodigo, campoTitulo, campoAutor},
                new double[]{0.2, 1.0, 0.7});

        JPanel acoes = new JPanel(new BorderLayout(16, 0));
        acoes.setOpaque(false);
        acoes.add(feedback, BorderLayout.CENTER);
        acoes.add(botaoCadastrar, BorderLayout.EAST);
        formulario.adicionarLinha(acoes, 12, 3);

        JPanel cartao = Componentes.cartao();
        cartao.setLayout(new BorderLayout());
        cartao.add(formulario, BorderLayout.CENTER);
        return cartao;
    }

    private JPanel montarTabela() {
        JTable tabela = Componentes.tabela(modelo);
        Componentes.definirLarguras(tabela, 90, 420, 260, 130);
        JPanel painel = new JPanel(new BorderLayout(0, 8));
        painel.setOpaque(false);
        painel.add(Componentes.rolagem(tabela), BorderLayout.CENTER);
        painel.add(resumo, BorderLayout.SOUTH);
        return painel;
    }

    private void cadastrar() {
        feedback.limpar();
        String codigo = campoCodigo.getText();
        String titulo = campoTitulo.getText();
        String autor = campoAutor.getText();

        Tarefas.executar(this,
                () -> controller.cadastrar(administrador.matricula(), codigo, titulo, autor),
                resultado -> {
                    if (resultado.sucesso()) {
                        campoCodigo.setText("");
                        campoTitulo.setText("");
                        campoAutor.setText("");
                        campoCodigo.requestFocusInWindow();
                        atualizar();
                        feedback.sucesso(resultado.mensagem());
                    } else {
                        feedback.erro(resultado.mensagem());
                    }
                }, botaoCadastrar);
    }
}
