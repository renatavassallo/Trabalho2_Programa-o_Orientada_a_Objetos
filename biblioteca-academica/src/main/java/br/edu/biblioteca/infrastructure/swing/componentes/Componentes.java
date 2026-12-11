package br.edu.biblioteca.infrastructure.swing.componentes;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.function.Function;

/**
 * Fábrica de componentes já estilizados. Centraliza o aspecto de campos, rótulos, cartões e tabelas
 * para que todas as telas fiquem padronizadas.
 */
public final class Componentes {

    private static final int LIMITE_COLUNA_ESTREITA = 140;
    private static final int MINIMO_COLUNA_LARGA = 110;

    private static final Border CAMPO_NORMAL = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDA, 1),
            BorderFactory.createEmptyBorder(7, 11, 7, 11));
    private static final Border CAMPO_COM_FOCO = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.FOCO, 2),
            BorderFactory.createEmptyBorder(6, 10, 6, 10));

    private Componentes() {
    }

    /**
     * Cria o título grande de uma tela.
     *
     * @param texto conteúdo
     * @return título grande de tela
     */
    public static JLabel titulo(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(Tema.fonte(Font.BOLD, 24));
        rotulo.setForeground(Tema.TEXTO);
        return rotulo;
    }

    /**
     * Cria o cabeçalho padrão de uma seção, com título e descrição.
     *
     * @param titulo    título da tela
     * @param descricao frase explicando o que a tela permite fazer
     * @return cabeçalho padrão das seções
     */
    public static JPanel cabecalho(String titulo, String descricao) {
        JPanel cabecalho = new JPanel(new java.awt.GridLayout(2, 1, 0, 4));
        cabecalho.setOpaque(false);
        cabecalho.add(titulo(titulo));
        cabecalho.add(subtitulo(descricao));
        return cabecalho;
    }

    /**
     * Cria um texto de apoio em cor suave.
     *
     * @param texto conteúdo
     * @return texto de apoio, em cor suave
     */
    public static JLabel subtitulo(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(Tema.fonte(Font.PLAIN, 14));
        rotulo.setForeground(Tema.TEXTO_SUAVE);
        return rotulo;
    }

    /**
     * Cria o rótulo de um campo e o associa a ele, para leitores de tela e atalhos de mnemônico.
     *
     * @param texto conteúdo do rótulo
     * @param campo componente descrito pelo rótulo
     * @return rótulo associado ao campo
     */
    public static JLabel rotulo(String texto, JComponent campo) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(Tema.fonte(Font.BOLD, 13));
        rotulo.setForeground(Tema.TEXTO);
        rotulo.setLabelFor(campo);
        return rotulo;
    }

    /**
     * Cria um campo de texto com o estilo padrão.
     *
     * @param colunas largura aproximada em caracteres
     * @return campo de texto estilizado
     */
    public static JTextField campoTexto(int colunas) {
        JTextField campo = new JTextField(colunas);
        estilizarCampo(campo);
        return campo;
    }

    /**
     * Cria um campo de senha com o estilo padrão.
     *
     * @param colunas largura aproximada em caracteres
     * @return campo de senha estilizado
     */
    public static JPasswordField campoSenha(int colunas) {
        JPasswordField campo = new JPasswordField(colunas);
        estilizarCampo(campo);
        return campo;
    }

    /**
     * Cria uma lista suspensa com o estilo padrão.
     *
     * @param itens opções exibidas
     * @param <T>   tipo das opções
     * @return lista suspensa estilizada
     */
    public static <T> JComboBox<T> combo(T[] itens) {
        JComboBox<T> combo = new JComboBox<>(itens);
        combo.setUI(new BasicComboBoxUI() {
            @Override
            protected javax.swing.JButton createArrowButton() {
                BasicArrowButton seta = new BasicArrowButton(SwingConstants.SOUTH, Tema.SUPERFICIE,
                        Tema.SUPERFICIE, Tema.TEXTO_SUAVE, Tema.SUPERFICIE);
                seta.setBorder(BorderFactory.createEmptyBorder());
                return seta;
            }

            @Override
            public void paintCurrentValueBackground(java.awt.Graphics g, java.awt.Rectangle area, boolean comFoco) {
                g.setColor(Tema.SUPERFICIE);
                g.fillRect(area.x, area.y, area.width, area.height);
            }

            @Override
            public void paintCurrentValue(java.awt.Graphics g, java.awt.Rectangle area, boolean comFoco) {
                Component valor = comboBox.getRenderer().getListCellRendererComponent(
                        listBox, comboBox.getSelectedItem(), -1, false, false);
                valor.setFont(comboBox.getFont());
                valor.setForeground(Tema.TEXTO);
                valor.setBackground(Tema.SUPERFICIE);
                currentValuePane.paintComponent(g, valor, comboBox, area.x, area.y, area.width, area.height, false);
            }
        });
        combo.setFont(Tema.fonte(Font.PLAIN, 14));
        combo.setBackground(Tema.SUPERFICIE);
        combo.setBorder(CAMPO_NORMAL);
        combo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                combo.setBorder(CAMPO_COM_FOCO);
            }

            @Override
            public void focusLost(FocusEvent e) {
                combo.setBorder(CAMPO_NORMAL);
            }
        });
        return combo;
    }

    /**
     * Define como cada opção de uma lista suspensa é exibida, sem alterar o valor selecionado.
     *
     * @param combo  lista suspensa
     * @param rotulo função que traduz a opção em texto
     * @param <T>    tipo das opções
     */
    public static <T> void definirRotulos(JComboBox<T> combo, Function<T, String> rotulo) {
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            @SuppressWarnings("unchecked")
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                          boolean selecionado, boolean comFoco) {
                super.getListCellRendererComponent(lista, valor, indice, selecionado, comFoco);
                setText(valor == null ? "" : rotulo.apply((T) valor));
                if (indice < 0) {
                    setBackground(Tema.SUPERFICIE);
                    setForeground(Tema.TEXTO);
                }
                setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                return this;
            }
        });
    }

    /**
     * Cria um cartão para agrupar conteúdo, como um formulário.
     *
     * @return painel branco com borda e margem interna, usado para agrupar formulários
     */
    public static JPanel cartao() {
        JPanel painel = new JPanel();
        painel.setBackground(Tema.SUPERFICIE);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA, 1),
                BorderFactory.createEmptyBorder(20, 22, 20, 22)));
        return painel;
    }

    /**
     * Aplica o estilo padrão a uma tabela.
     *
     * @param modelo dados da tabela
     * @return tabela estilizada, com ordenação por clique no cabeçalho
     */
    public static JTable tabela(TableModel modelo) {
        JTable tabela = new JTable(modelo);
        tabela.setFont(Tema.fonte(Font.PLAIN, 14));
        tabela.setForeground(Tema.TEXTO);
        tabela.setRowHeight(34);
        tabela.setShowVerticalLines(false);
        tabela.setGridColor(Tema.BORDA);
        tabela.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tabela.setSelectionBackground(Tema.SELECAO);
        tabela.setSelectionForeground(Tema.TEXTO);
        tabela.setFillsViewportHeight(true);
        tabela.setAutoCreateRowSorter(true);
        tabela.setDefaultRenderer(Object.class, new RenderizadorZebrado());
        tabela.setDefaultRenderer(Integer.class, new RenderizadorZebrado());

        JTableHeader cabecalho = tabela.getTableHeader();
        cabecalho.setReorderingAllowed(false);
        cabecalho.setPreferredSize(new java.awt.Dimension(0, 38));
        cabecalho.setDefaultRenderer(new RenderizadorCabecalho());
        return tabela;
    }

    /**
     * Define a largura de cada coluna. Colunas estreitas (até {@value #LIMITE_COLUNA_ESTREITA} px)
     * mantêm sua largura para o conteúdo nunca ser cortado; as largas dividem o espaço restante e
     * podem encolher até {@value #MINIMO_COLUNA_LARGA} px.
     *
     * @param tabela   tabela a configurar
     * @param larguras largura preferida de cada coluna, na ordem do modelo
     */
    public static void definirLarguras(JTable tabela, int... larguras) {
        for (int coluna = 0; coluna < larguras.length; coluna++) {
            var colunaDaTabela = tabela.getColumnModel().getColumn(coluna);
            colunaDaTabela.setPreferredWidth(larguras[coluna]);
            colunaDaTabela.setMinWidth(larguras[coluna] <= LIMITE_COLUNA_ESTREITA
                    ? larguras[coluna] : MINIMO_COLUNA_LARGA);
        }
    }

    /**
     * Envolve uma tabela em um painel de rolagem com a borda padrão.
     *
     * @param tabela tabela a ser rolada
     * @return painel de rolagem com a borda padrão
     */
    public static JScrollPane rolagem(JTable tabela) {
        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1));
        rolagem.getViewport().setBackground(Tema.SUPERFICIE);
        return rolagem;
    }

    /**
     * Converte a linha selecionada na tela (que pode estar ordenada) para a linha do modelo.
     *
     * @param tabela tabela consultada
     * @return índice da linha no modelo, ou -1 se nada estiver selecionado
     */
    public static int linhaSelecionadaNoModelo(JTable tabela) {
        int linhaNaTela = tabela.getSelectedRow();
        return linhaNaTela < 0 ? -1 : tabela.convertRowIndexToModel(linhaNaTela);
    }

    /**
     * Faz a tecla Enter nos campos informados disparar uma ação.
     *
     * @param acao   ação a executar
     * @param campos campos que respondem ao Enter
     */
    public static void aoPressionarEnter(Runnable acao, JTextField... campos) {
        for (JTextField campo : campos) {
            campo.addActionListener(e -> acao.run());
        }
    }

    /**
     * Prepara um texto para ser exibido em um rótulo com quebra automática de linha.
     *
     * @param texto   conteúdo (é escapado, pois pode vir de entrada do usuário)
     * @param largura largura máxima em pixels
     * @return texto em HTML pronto para {@link JLabel#setText(String)}
     */
    public static String textoQuebravel(String texto, int largura) {
        String seguro = texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        return "<html><div style='width:" + largura + "px'>" + seguro + "</div></html>";
    }

    private static void estilizarCampo(JTextField campo) {
        campo.setFont(Tema.fonte(Font.PLAIN, 14));
        campo.setForeground(Tema.TEXTO);
        campo.setBackground(Tema.SUPERFICIE);
        campo.setCaretColor(Tema.TEXTO);
        campo.setBorder(CAMPO_NORMAL);
        campo.setMinimumSize(new java.awt.Dimension(48, campo.getPreferredSize().height));
        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                campo.setBorder(CAMPO_COM_FOCO);
            }

            @Override
            public void focusLost(FocusEvent e) {
                campo.setBorder(CAMPO_NORMAL);
            }
        });
    }

    private static final class RenderizadorZebrado extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionada,
                                                       boolean comFoco, int linha, int coluna) {
            super.getTableCellRendererComponent(tabela, valor, selecionada, false, linha, coluna);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            setHorizontalAlignment(LEFT);
            if (!selecionada) {
                setBackground(linha % 2 == 0 ? Tema.SUPERFICIE : Tema.ZEBRA);
            }
            return this;
        }
    }

    private static final class RenderizadorCabecalho extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionada,
                                                       boolean comFoco, int linha, int coluna) {
            super.getTableCellRendererComponent(tabela, valor, false, false, linha, coluna);
            setFont(Tema.fonte(Font.BOLD, 13));
            setForeground(Tema.TEXTO);
            setBackground(new java.awt.Color(0xE9EEF5));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDA),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
            setHorizontalAlignment(LEFT);
            return this;
        }
    }
}
