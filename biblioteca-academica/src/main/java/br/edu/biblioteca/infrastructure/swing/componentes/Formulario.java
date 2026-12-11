package br.edu.biblioteca.infrastructure.swing.componentes;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Painel que organiza campos de formulário com rótulo acima de cada campo, mantendo
 * alinhamentos e espaçamentos idênticos em todas as telas.
 */
public class Formulario extends JPanel {

    private static final int ESPACO_ENTRE_CAMPOS = 14;
    private static final int ESPACO_ROTULO = 5;
    private static final int ESPACO_ENTRE_COLUNAS = 14;

    private int linha;

    /**
     * Cria um formulário vazio e transparente.
     */
    public Formulario() {
        super(new GridBagLayout());
        setOpaque(false);
    }

    /**
     * Adiciona um campo em uma linha própria, ocupando toda a largura.
     *
     * @param textoDoRotulo texto exibido acima do campo
     * @param campo         componente de entrada
     */
    public void adicionarCampo(String textoDoRotulo, JComponent campo) {
        adicionarCampo(textoDoRotulo, campo, 1);
    }

    /**
     * Adiciona um campo em uma linha própria, atravessando várias colunas da grade.
     *
     * @param textoDoRotulo   texto exibido acima do campo
     * @param campo           componente de entrada
     * @param colunasOcupadas quantidade de colunas que o campo atravessa
     */
    public void adicionarCampo(String textoDoRotulo, JComponent campo, int colunasOcupadas) {
        int espacoAcima = linha == 0 ? 0 : ESPACO_ENTRE_CAMPOS;
        GridBagConstraints posicaoDoRotulo = restricoes(0, linha, 1);
        posicaoDoRotulo.gridwidth = colunasOcupadas;
        posicaoDoRotulo.insets = new Insets(espacoAcima, 0, ESPACO_ROTULO, 0);
        add(Componentes.rotulo(textoDoRotulo, campo), posicaoDoRotulo);

        GridBagConstraints posicaoDoCampo = restricoes(0, linha + 1, 1);
        posicaoDoCampo.gridwidth = colunasOcupadas;
        add(campo, posicaoDoCampo);
        linha += 2;
    }

    /**
     * Adiciona vários campos lado a lado na mesma linha.
     *
     * @param rotulos textos exibidos acima de cada campo
     * @param campos  componentes de entrada, na mesma ordem dos rótulos
     * @param pesos   proporção da largura que cada coluna recebe
     */
    public void adicionarLinhaDeCampos(String[] rotulos, JComponent[] campos, double[] pesos) {
        int espacoAcima = linha == 0 ? 0 : ESPACO_ENTRE_CAMPOS;
        for (int coluna = 0; coluna < campos.length; coluna++) {
            int espacoEsquerda = coluna == 0 ? 0 : ESPACO_ENTRE_COLUNAS;
            GridBagConstraints posicao = restricoes(coluna, linha, pesos[coluna]);
            posicao.insets = new Insets(espacoAcima, espacoEsquerda, ESPACO_ROTULO, 0);
            add(Componentes.rotulo(rotulos[coluna], campos[coluna]), posicao);

            GridBagConstraints posicaoDoCampo = restricoes(coluna, linha + 1, pesos[coluna]);
            posicaoDoCampo.insets = new Insets(0, espacoEsquerda, 0, 0);
            add(campos[coluna], posicaoDoCampo);
        }
        linha += 2;
    }

    /**
     * Adiciona um componente (mensagem, botão) ocupando uma linha inteira abaixo dos campos.
     *
     * @param componente     componente a adicionar
     * @param espacoAcima    espaço, em pixels, entre o componente e a linha anterior
     * @param colunasOcupadas quantidade de colunas que o componente atravessa
     */
    public void adicionarLinha(JComponent componente, int espacoAcima, int colunasOcupadas) {
        GridBagConstraints posicao = restricoes(0, linha, 1);
        posicao.gridwidth = colunasOcupadas;
        posicao.insets = new Insets(espacoAcima, 0, 0, 0);
        add(componente, posicao);
        linha++;
    }

    private GridBagConstraints restricoes(int coluna, int linhaDaGrade, double peso) {
        GridBagConstraints restricoes = new GridBagConstraints();
        restricoes.gridx = coluna;
        restricoes.gridy = linhaDaGrade;
        restricoes.weightx = peso;
        restricoes.fill = GridBagConstraints.HORIZONTAL;
        restricoes.anchor = GridBagConstraints.NORTHWEST;
        return restricoes;
    }
}
