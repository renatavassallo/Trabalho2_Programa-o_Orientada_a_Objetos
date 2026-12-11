package br.edu.biblioteca.infrastructure.swing.componentes;

import br.edu.biblioteca.adapters.presenters.MensagemPresenter;
import br.edu.biblioteca.application.dto.UsuarioResponse;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Janela principal com barra lateral de navegação e área de conteúdo, base das áreas do
 * administrador e do usuário. Só cuida de navegação: o conteúdo de cada seção é um painel
 * recebido de fora.
 */
public abstract class JanelaPrincipal extends JFrame {

    private static final int LARGURA_LATERAL = 230;

    private final CardLayout cartas = new CardLayout();
    private final JPanel conteudo = new JPanel(cartas);
    private final JPanel menu = new JPanel();
    private final JPanel botoesDeSecao = new JPanel();
    private final Map<BotaoTema, SecaoDaJanela> secoes = new LinkedHashMap<>();

    private record SecaoDaJanela(String titulo, JComponent painel) {
    }

    /**
     * Monta a janela com barra lateral de navegação, área de conteúdo e botão de saída.
     *
     * @param tituloDaArea nome da área, exibido na barra lateral e no título da janela
     * @param usuario      usuário autenticado, exibido na barra lateral
     * @param presenter    tradução do perfil do usuário para texto
     * @param aoSair       ação executada quando o usuário clica em "Sair"
     */
    protected JanelaPrincipal(String tituloDaArea, UsuarioResponse usuario,
                              MensagemPresenter presenter, Runnable aoSair) {
        super("Biblioteca Acadêmica - " + tituloDaArea);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(920, 600));
        setSize(1120, 720);
        setLocationRelativeTo(null);

        montarMenu(tituloDaArea, usuario, presenter, aoSair);
        conteudo.setBackground(Tema.FUNDO);
        conteudo.setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(menu, BorderLayout.WEST);
        getContentPane().add(conteudo, BorderLayout.CENTER);
    }

    /**
     * Adiciona uma seção à navegação. Se o painel implementar {@link Atualizavel}, ele é
     * recarregado toda vez que a seção é aberta.
     *
     * @param titulo texto do botão de navegação
     * @param painel conteúdo da seção
     */
    public void adicionarSecao(String titulo, JComponent painel) {
        BotaoTema botao = new BotaoTema(titulo, BotaoTema.Estilo.NAVEGACAO);
        botao.setAlignmentX(LEFT_ALIGNMENT);
        botao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        botao.addActionListener(e -> abrirSecao(botao));

        botoesDeSecao.add(botao);
        botoesDeSecao.add(Box.createVerticalStrut(6));

        secoes.put(botao, new SecaoDaJanela(titulo, painel));
        conteudo.add(painel, titulo);
    }

    /**
     * Mostra a janela com a primeira seção aberta.
     */
    public void exibir() {
        secoes.keySet().stream().findFirst().ifPresent(this::abrirSecao);
        setVisible(true);
    }

    private void abrirSecao(BotaoTema botaoClicado) {
        secoes.forEach((botao, secao) -> botao.setSelecionado(botao == botaoClicado));
        SecaoDaJanela secao = secoes.get(botaoClicado);
        cartas.show(conteudo, secao.titulo());
        if (secao.painel() instanceof Atualizavel atualizavel) {
            atualizavel.atualizar();
        }
    }

    private void montarMenu(String tituloDaArea, UsuarioResponse usuario,
                            MensagemPresenter presenter, Runnable aoSair) {
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Tema.LATERAL);
        menu.setBorder(BorderFactory.createEmptyBorder(26, 18, 22, 18));
        menu.setPreferredSize(new Dimension(LARGURA_LATERAL, 0));

        botoesDeSecao.setLayout(new BoxLayout(botoesDeSecao, BoxLayout.Y_AXIS));
        botoesDeSecao.setOpaque(false);
        botoesDeSecao.setAlignmentX(LEFT_ALIGNMENT);

        JLabel marca = new JLabel("Biblioteca Acadêmica");
        marca.setFont(Tema.fonte(Font.BOLD, 17));
        marca.setForeground(java.awt.Color.WHITE);
        marca.setAlignmentX(LEFT_ALIGNMENT);

        JLabel area = new JLabel(tituloDaArea);
        area.setFont(Tema.fonte(Font.PLAIN, 13));
        area.setForeground(Tema.TEXTO_LATERAL);
        area.setAlignmentX(LEFT_ALIGNMENT);

        JLabel nome = new JLabel(Componentes.textoQuebravel(usuario.nome(), LARGURA_LATERAL - 60));
        nome.setFont(Tema.fonte(Font.BOLD, 14));
        nome.setForeground(java.awt.Color.WHITE);
        nome.setAlignmentX(LEFT_ALIGNMENT);

        JLabel perfil = new JLabel(presenter.rotulo(usuario.tipo()) + " - matrícula " + usuario.matricula());
        perfil.setFont(Tema.fonte(Font.PLAIN, 12));
        perfil.setForeground(Tema.TEXTO_LATERAL);
        perfil.setAlignmentX(LEFT_ALIGNMENT);

        BotaoTema sair = new BotaoTema("Sair", BotaoTema.Estilo.NAVEGACAO);
        sair.setAlignmentX(LEFT_ALIGNMENT);
        sair.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        sair.addActionListener(e -> {
            dispose();
            aoSair.run();
        });

        menu.add(marca);
        menu.add(Box.createVerticalStrut(2));
        menu.add(area);
        menu.add(Box.createVerticalStrut(28));
        menu.add(nome);
        menu.add(Box.createVerticalStrut(2));
        menu.add(perfil);
        menu.add(Box.createVerticalStrut(28));
        menu.add(botoesDeSecao);
        menu.add(Box.createVerticalGlue());
        menu.add(sair);
    }
}
