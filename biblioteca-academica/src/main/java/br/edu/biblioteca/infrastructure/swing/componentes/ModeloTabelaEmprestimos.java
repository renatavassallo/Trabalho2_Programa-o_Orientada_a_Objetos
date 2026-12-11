package br.edu.biblioteca.infrastructure.swing.componentes;

import br.edu.biblioteca.adapters.presenters.MensagemPresenter;
import br.edu.biblioteca.application.dto.EmprestimoResponse;

import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Modelo de tabela para listas de empréstimos. A coluna com o nome do usuário só aparece
 * nas telas administrativas.
 */
public class ModeloTabelaEmprestimos extends AbstractTableModel {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String VAZIO = "-";

    private final MensagemPresenter presenter;
    private final String[] colunas;
    private final boolean exibirUsuario;
    private List<EmprestimoResponse> emprestimos = List.of();

    /**
     * Cria um modelo de tabela vazio.
     *
     * @param presenter     tradução das situações para texto
     * @param exibirUsuario {@code true} para incluir a coluna com o nome do usuário
     */
    public ModeloTabelaEmprestimos(MensagemPresenter presenter, boolean exibirUsuario) {
        this.presenter = presenter;
        this.exibirUsuario = exibirUsuario;
        this.colunas = exibirUsuario
                ? new String[]{"Nº", "Usuário", "Livro", "Situação", "Prazo", "Atraso"}
                : new String[]{"Nº", "Livro", "Situação", "Prazo", "Atraso"};
    }

    /**
     * Substitui o conteúdo da tabela.
     *
     * @param novos empréstimos a exibir
     */
    public void setEmprestimos(List<EmprestimoResponse> novos) {
        this.emprestimos = List.copyOf(novos);
        fireTableDataChanged();
    }

    /**
     * Obtém o empréstimo exibido em uma linha da tabela.
     *
     * @param linha índice da linha no modelo
     * @return empréstimo exibido na linha
     */
    public EmprestimoResponse emprestimoEm(int linha) {
        return emprestimos.get(linha);
    }

    @Override
    public int getRowCount() {
        return emprestimos.size();
    }

    @Override
    public int getColumnCount() {
        return colunas.length;
    }

    @Override
    public String getColumnName(int coluna) {
        return colunas[coluna];
    }

    @Override
    public Class<?> getColumnClass(int coluna) {
        return coluna == 0 ? Integer.class : String.class;
    }

    @Override
    public Object getValueAt(int linha, int coluna) {
        EmprestimoResponse emprestimo = emprestimos.get(linha);
        int posicao = exibirUsuario || coluna == 0 ? coluna : coluna + 1;
        return switch (posicao) {
            case 0 -> emprestimo.id();
            case 1 -> emprestimo.nomeUsuario();
            case 2 -> emprestimo.tituloLivro();
            case 3 -> presenter.rotulo(emprestimo.status());
            case 4 -> emprestimo.dataPrevistaDevolucao() == null
                    ? VAZIO : DATA.format(emprestimo.dataPrevistaDevolucao());
            default -> emprestimo.diasDeAtraso() > 0 ? emprestimo.diasDeAtraso() + " dia(s)" : VAZIO;
        };
    }
}
