package br.edu.biblioteca.infrastructure.swing.componentes;

import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import java.awt.Font;

/**
 * Área de mensagem de sucesso ou erro exibida junto ao formulário. Quebra linhas longas e
 * reserva espaço fixo, para o layout não "pular" quando uma mensagem aparece.
 */
public class Feedback extends JTextArea {

    /**
     * Cria a área de mensagem, inicialmente vazia.
     */
    public Feedback() {
        super(2, 20);
        setEditable(false);
        setFocusable(false);
        setLineWrap(true);
        setWrapStyleWord(true);
        setOpaque(false);
        setBorder(new EmptyBorder(0, 0, 0, 0));
        setFont(Tema.fonte(Font.BOLD, 13));
    }

    /**
     * Exibe uma mensagem de sucesso.
     *
     * @param mensagem texto a mostrar
     */
    public void sucesso(String mensagem) {
        setForeground(Tema.SUCESSO);
        setText(mensagem);
    }

    /**
     * Exibe uma mensagem de erro.
     *
     * @param mensagem texto a mostrar
     */
    public void erro(String mensagem) {
        setForeground(Tema.ERRO);
        setText(mensagem);
    }

    /**
     * Apaga a mensagem atual.
     */
    public void limpar() {
        setText("");
    }
}
