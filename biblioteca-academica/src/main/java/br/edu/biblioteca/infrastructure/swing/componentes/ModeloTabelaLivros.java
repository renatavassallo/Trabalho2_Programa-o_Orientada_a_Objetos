package br.edu.biblioteca.infrastructure.swing.componentes;

import br.edu.biblioteca.application.dto.LivroResponse;

import javax.swing.table.AbstractTableModel;
import java.util.List;

/**
 * Modelo de tabela para listas de livros, compartilhado pelas telas de acervo.
 */
public class ModeloTabelaLivros extends AbstractTableModel {

    private static final String[] COLUNAS = {"Código", "Título", "Autor", "Situação"};

    private List<LivroResponse> livros = List.of();

    /**
     * Cria um modelo de tabela vazio.
     */
    public ModeloTabelaLivros() {
        // começa vazio; o conteúdo chega por {@link #setLivros(List)}
    }

    /**
     * Substitui o conteúdo da tabela.
     *
     * @param novosLivros livros a exibir
     */
    public void setLivros(List<LivroResponse> novosLivros) {
        this.livros = List.copyOf(novosLivros);
        fireTableDataChanged();
    }

    /**
     * Obtém o livro exibido em uma linha da tabela.
     *
     * @param linha índice da linha no modelo
     * @return livro exibido na linha
     */
    public LivroResponse livroEm(int linha) {
        return livros.get(linha);
    }

    @Override
    public int getRowCount() {
        return livros.size();
    }

    @Override
    public int getColumnCount() {
        return COLUNAS.length;
    }

    @Override
    public String getColumnName(int coluna) {
        return COLUNAS[coluna];
    }

    @Override
    public Class<?> getColumnClass(int coluna) {
        return coluna == 0 ? Integer.class : String.class;
    }

    @Override
    public Object getValueAt(int linha, int coluna) {
        LivroResponse livro = livros.get(linha);
        return switch (coluna) {
            case 0 -> livro.codigo();
            case 1 -> livro.titulo();
            case 2 -> livro.autor();
            default -> livro.disponivel() ? "Disponível" : "Emprestado";
        };
    }
}
