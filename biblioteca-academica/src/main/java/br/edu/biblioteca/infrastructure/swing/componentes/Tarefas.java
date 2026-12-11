package br.edu.biblioteca.infrastructure.swing.componentes;

import javax.swing.AbstractButton;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Window;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Executa trabalho fora da thread de interface para que a janela não trave durante operações
 * demoradas (como consultas ao banco), exibindo cursor de espera e bloqueando os botões envolvidos.
 */
public final class Tarefas {

    private static final Logger LOG = Logger.getLogger(Tarefas.class.getName());

    private Tarefas() {
    }

    /**
     * Executa o trabalho em segundo plano e entrega o resultado na thread de interface.
     *
     * @param origem      componente que originou a ação, usado para localizar a janela
     * @param trabalho    operação demorada; roda fora da thread de interface
     * @param aoConcluir  tratamento do resultado; roda na thread de interface
     * @param botoes      botões desabilitados enquanto a operação estiver em andamento
     * @param <T>         tipo produzido pelo trabalho
     */
    public static <T> void executar(Component origem, Supplier<T> trabalho, Consumer<T> aoConcluir,
                                    AbstractButton... botoes) {
        Window janela = origem instanceof Window propria ? propria : SwingUtilities.getWindowAncestor(origem);
        Cursor cursorAnterior = janela == null ? null : janela.getCursor();
        boolean[] estadosAnteriores = new boolean[botoes.length];
        if (janela != null) {
            janela.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        }
        for (int i = 0; i < botoes.length; i++) {
            estadosAnteriores[i] = botoes[i].isEnabled();
            botoes[i].setEnabled(false);
        }

        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() {
                return trabalho.get();
            }

            @Override
            protected void done() {
                if (janela != null) {
                    janela.setCursor(cursorAnterior);
                }
                for (int i = 0; i < botoes.length; i++) {
                    botoes[i].setEnabled(estadosAnteriores[i]);
                }
                try {
                    aoConcluir.accept(get());
                } catch (Exception e) {
                    LOG.log(Level.SEVERE, "Falha ao executar tarefa em segundo plano", e);
                    JOptionPane.showMessageDialog(origem,
                            "Ocorreu um erro inesperado. Tente novamente.", "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
