package br.edu.biblioteca.infrastructure.swing.componentes;

import javax.swing.JButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

/**
 * Botão com a identidade visual da aplicação: cantos arredondados, realce ao passar o mouse
 * e contorno visível quando recebe o foco do teclado.
 */
public class BotaoTema extends JButton {

    /** Variações visuais disponíveis. */
    public enum Estilo {
        /** Ação principal da tela. */
        PRIMARIO,
        /** Ação complementar. */
        SECUNDARIO,
        /** Ação destrutiva ou de recusa. */
        PERIGO,
        /** Item da barra lateral de navegação. */
        NAVEGACAO
    }

    private static final int RAIO = 10;

    private final Estilo estilo;
    private boolean selecionado;

    /**
     * Cria um botão com o texto e a variação visual informados.
     *
     * @param texto  rótulo do botão
     * @param estilo variação visual
     */
    public BotaoTema(String texto, Estilo estilo) {
        super(texto);
        this.estilo = estilo;
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(Tema.fonte(Font.BOLD, 14));
        setMargin(new Insets(8, 18, 8, 18));
        setPreferredSize(new Dimension(getPreferredSize().width, 40));
        if (estilo == Estilo.NAVEGACAO) {
            setHorizontalAlignment(LEFT);
            setMargin(new Insets(8, 16, 8, 16));
        }
        atualizarCorDoTexto();
    }

    /**
     * Marca o botão de navegação como a seção atualmente exibida.
     *
     * @param selecionado {@code true} para destacar o botão
     */
    public void setSelecionado(boolean selecionado) {
        this.selecionado = selecionado;
        atualizarCorDoTexto();
        repaint();
    }

    @Override
    public void setEnabled(boolean habilitado) {
        super.setEnabled(habilitado);
        atualizarCorDoTexto();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color fundo = corDeFundo();
        if (fundo != null) {
            g2.setColor(fundo);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), RAIO, RAIO);
        }
        if (estilo == Estilo.SECUNDARIO && isEnabled()) {
            g2.setColor(getModel().isRollover() ? Tema.PRIMARIA : Tema.BORDA);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RAIO, RAIO);
        }
        if (isFocusOwner()) {
            g2.setColor(Tema.FOCO);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, RAIO, RAIO);
        }
        g2.dispose();
        super.paintComponent(g);
    }

    private Color corDeFundo() {
        if (!isEnabled()) {
            return estilo == Estilo.NAVEGACAO ? null : Tema.DESABILITADO;
        }
        boolean pressionado = getModel().isPressed();
        boolean sobre = getModel().isRollover();
        return switch (estilo) {
            case PRIMARIO -> pressionado || sobre ? Tema.PRIMARIA_ESCURA : Tema.PRIMARIA;
            case PERIGO -> pressionado || sobre ? Tema.ERRO_ESCURO : Tema.ERRO;
            case SECUNDARIO -> pressionado ? Tema.SELECAO : sobre ? Tema.ZEBRA : Tema.SUPERFICIE;
            case NAVEGACAO -> selecionado ? Tema.PRIMARIA : sobre || pressionado ? Tema.LATERAL_REALCE : null;
        };
    }

    private void atualizarCorDoTexto() {
        if (!isEnabled()) {
            setForeground(Tema.TEXTO_DESABILITADO);
            return;
        }
        setForeground(switch (estilo) {
            case PRIMARIO, PERIGO -> Color.WHITE;
            case SECUNDARIO -> Tema.PRIMARIA;
            case NAVEGACAO -> selecionado ? Color.WHITE : Tema.TEXTO_LATERAL;
        });
    }
}
