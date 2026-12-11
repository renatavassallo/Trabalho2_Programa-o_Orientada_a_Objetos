package br.edu.biblioteca.infrastructure.swing.componentes;

import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import java.awt.Color;
import java.awt.Font;

/**
 * Identidade visual da aplicação: paleta de cores, tipografia e padrões globais do Swing.
 * Todas as telas buscam cores e fontes aqui, garantindo aparência consistente.
 */
public final class Tema {

    /** Fundo geral das janelas. */
    public static final Color FUNDO = new Color(0xF3F5F8);
    /** Fundo de cartões, campos e tabelas. */
    public static final Color SUPERFICIE = Color.WHITE;
    /** Cor principal da marca, usada em ações primárias e destaques. */
    public static final Color PRIMARIA = new Color(0x2F5D8C);
    /** Variação escurecida da cor principal, usada ao passar o mouse ou pressionar. */
    public static final Color PRIMARIA_ESCURA = new Color(0x244A70);
    /** Fundo da barra lateral de navegação. */
    public static final Color LATERAL = new Color(0x1B2A41);
    /** Realce de itens da barra lateral ao passar o mouse. */
    public static final Color LATERAL_REALCE = new Color(0x2A3D5A);
    /** Texto principal. */
    public static final Color TEXTO = new Color(0x1F2933);
    /** Texto secundário e legendas. */
    public static final Color TEXTO_SUAVE = new Color(0x5B6675);
    /** Texto sobre a barra lateral. */
    public static final Color TEXTO_LATERAL = new Color(0xD5DDEA);
    /** Bordas de campos, cartões e tabelas. */
    public static final Color BORDA = new Color(0xD0D5DD);
    /** Mensagens de sucesso. */
    public static final Color SUCESSO = new Color(0x1E7A46);
    /** Mensagens de erro e ações destrutivas. */
    public static final Color ERRO = new Color(0xB42318);
    /** Variação escurecida da cor de erro. */
    public static final Color ERRO_ESCURO = new Color(0x8E1B12);
    /** Linhas alternadas das tabelas. */
    public static final Color ZEBRA = new Color(0xF7F9FC);
    /** Linha selecionada das tabelas. */
    public static final Color SELECAO = new Color(0xD6E4F5);
    /** Contorno do elemento que está com o foco do teclado. */
    public static final Color FOCO = new Color(0x4C9BE8);
    /** Fundo de botões desabilitados. */
    public static final Color DESABILITADO = new Color(0xE4E7EC);
    /** Texto de botões desabilitados. */
    public static final Color TEXTO_DESABILITADO = new Color(0x8A94A3);

    private static final String FAMILIA = "Segoe UI";

    private Tema() {
    }

    /**
     * Cria uma fonte padrão da aplicação.
     *
     * @param estilo  {@link Font#PLAIN} ou {@link Font#BOLD}
     * @param tamanho tamanho em pontos
     * @return fonte configurada
     */
    public static Font fonte(int estilo, float tamanho) {
        return new Font(FAMILIA, estilo, 1).deriveFont(tamanho);
    }

    /**
     * Aplica os padrões visuais aos componentes nativos do Swing (diálogos, tooltips etc.).
     * Deve ser chamado uma vez, antes de criar qualquer janela.
     */
    public static void aplicar() {
        FontUIResource padrao = new FontUIResource(fonte(Font.PLAIN, 14));
        for (String chave : new String[]{"Label.font", "TextField.font", "PasswordField.font", "ComboBox.font",
                "Button.font", "Table.font", "OptionPane.messageFont", "OptionPane.buttonFont",
                "ToolTip.font", "TextArea.font"}) {
            UIManager.put(chave, padrao);
        }
        UIManager.put("Panel.background", FUNDO);
        UIManager.put("OptionPane.background", SUPERFICIE);
        UIManager.put("OptionPane.messageForeground", TEXTO);
        UIManager.put("Label.foreground", TEXTO);
        UIManager.put("Button.disabledText", TEXTO_DESABILITADO);
        UIManager.put("List.background", SUPERFICIE);
        UIManager.put("List.foreground", TEXTO);
        UIManager.put("List.selectionBackground", SELECAO);
        UIManager.put("List.selectionForeground", TEXTO);
    }
}
