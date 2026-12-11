
package biblioteca.infrastructure.persistence.mysql;

import biblioteca.domain.modelo.Livro;
import biblioteca.domain.modelo.Pessoa;
import biblioteca.domain.modelo.SolicitacaoEmprestimo;
import biblioteca.domain.repositorios.EmprestimoRepository;
import biblioteca.infrastructure.persistence.connection.ConnectionFactory;
import biblioteca.infrastructure.persistence.mappers.LivroMapper;
import biblioteca.infrastructure.persistence.mappers.UsuarioMapper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementação MySQL do repositório de empréstimos.
 *
 * <p>Responsável por registrar solicitações, consultar empréstimos,
 * aprovar e negar solicitações e registrar devoluções.</p>
 *
 * <p>Utiliza JDBC e PreparedStatement para executar operações
 * no banco de dados. As operações compostas utilizam transações
 * para manter a consistência das informações.</p>
 */
public class MySqlEmprestimoRepository implements EmprestimoRepository {

    /**
     * Registra uma nova solicitação de empréstimo.
     *
     * @param solicitacao solicitação que será persistida
     * @throws RuntimeException caso ocorra um erro de acesso ao banco
     */
    @Override
    public void solicitar(SolicitacaoEmprestimo solicitacao) {
        String sql = "INSERT INTO emprestimos (usuario_matricula, livro_codigo, status) VALUES (?, ?, 'PENDENTE')";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, solicitacao.getUsuario().getMatricula());
            stmt.setInt(2, solicitacao.getLivro().getCodigo());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao solicitar empréstimo.", e);
        }
    }

    /**
     * Lista todas as solicitações que aguardam aprovação.
     *
     * @return lista de solicitações pendentes
     */
    @Override
    public List<SolicitacaoEmprestimo> listarPendentes() {
        return listarPorStatus("PENDENTE");
    }

    /**
     * Lista os empréstimos que foram aprovados e permanecem ativos.
     *
     * @return lista de empréstimos ativos
     */
    @Override
    public List<SolicitacaoEmprestimo> listarAtivos() {
        return listarPorStatus("APROVADO");
    }

    /**
     * Recupera solicitações de empréstimo de acordo com o status.
     *
     * <p>Os dados dos usuários e livros são reconstruídos
     * utilizando os respectivos mapeadores.</p>
     *
     * @param status situação utilizada como filtro
     * @return lista de solicitações encontradas
     * @throws RuntimeException caso ocorra um erro de acesso ao banco
     */
    private List<SolicitacaoEmprestimo> listarPorStatus(String status) {
        String sql = """
                SELECT e.status AS emp_status, u.*, l.*
                FROM emprestimos e
                JOIN usuarios u ON e.usuario_matricula = u.matricula
                JOIN livros l ON e.livro_codigo = l.codigo
                WHERE e.status = ?
                ORDER BY e.data_solicitacao ASC
                """;

        List<SolicitacaoEmprestimo> lista = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Pessoa usuario = UsuarioMapper.fromResultSet(rs);
                    Livro livro = LivroMapper.fromResultSet(rs);

                    SolicitacaoEmprestimo sol =
                            new SolicitacaoEmprestimo(livro, usuario);

                    sol.setStatus(rs.getString("emp_status"));
                    lista.add(sol);
                }
            }

            return lista;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erro ao listar empréstimos com status: " + status, e);
        }
    }

    /**
     * Lista os livros atualmente emprestados por determinado usuário.
     *
     * @param matricula matrícula do usuário consultado
     * @return lista de livros emprestados pelo usuário
     * @throws RuntimeException caso ocorra um erro de acesso ao banco
     */
    @Override
    public List<Livro> listarLivrosEmprestadosPorUsuario(String matricula) {
        String sql = """
                SELECT l.* FROM livros l
                JOIN emprestimos e ON e.livro_codigo = l.codigo
                WHERE e.usuario_matricula = ? AND e.status = 'APROVADO'
                """;

        List<Livro> livros = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, matricula);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    livros.add(LivroMapper.fromResultSet(rs));
                }
            }

            return livros;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erro ao listar livros emprestados do usuário: " + matricula, e);
        }
    }

    /**
     * Aprova uma solicitação pendente e atualiza a disponibilidade
     * do livro correspondente.
     *
     * <p>A aprovação, a atualização do livro e o registro de auditoria
     * são executados dentro da mesma transação.</p>
     *
     * @param matriculaUsuario matrícula do usuário solicitante
     * @param codigoLivro código identificador do livro
     * @param matriculaAdmin matrícula do administrador responsável
     * @throws RuntimeException caso a solicitação não seja encontrada,
     *         o livro não esteja disponível ou ocorra falha no banco
     */
    @Override
    public void aprovarEmprestimo(
            String matriculaUsuario,
            int codigoLivro,
            String matriculaAdmin) {

        String sqlAprova = "UPDATE emprestimos SET status = 'APROVADO' WHERE usuario_matricula = ? AND livro_codigo = ? AND status = 'PENDENTE'";
        String sqlLivro = "UPDATE livros SET disponivel = FALSE WHERE codigo = ? AND disponivel = TRUE";
        String sqlAudit = "INSERT INTO auditoria (usuario_matricula, acao, detalhes) VALUES (?, 'APROVAR_EMPRESTIMO', ?)";

        Connection conn = null;

        try {
            conn = ConnectionFactory.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(sqlAprova)) {
                stmt.setString(1, matriculaUsuario);
                stmt.setInt(2, codigoLivro);

                if (stmt.executeUpdate() == 0) {
                    throw new SQLException("Solicitação pendente não encontrada.");
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement(sqlLivro)) {
                stmt.setInt(1, codigoLivro);

                if (stmt.executeUpdate() == 0) {
                    throw new SQLException("Livro indisponível para empréstimo.");
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement(sqlAudit)) {
                stmt.setString(1, matriculaAdmin);
                stmt.setString(2,
                        "Empréstimo aprovado: livro " + codigoLivro
                                + " para matrícula " + matriculaUsuario);
                stmt.executeUpdate();
            }

            conn.commit();

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }

            throw new RuntimeException(
                    "Erro transacional ao aprovar empréstimo.", e);

        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    /**
     * Nega uma solicitação de empréstimo que esteja pendente.
     *
     * @param matriculaUsuario matrícula do usuário solicitante
     * @param codigoLivro código identificador do livro
     * @param matriculaAdmin matrícula do administrador responsável
     * @throws RuntimeException caso ocorra um erro de acesso ao banco
     */
    @Override
    public void negarEmprestimo(
            String matriculaUsuario,
            int codigoLivro,
            String matriculaAdmin) {

        String sql = "UPDATE emprestimos SET status = 'NEGADO' WHERE usuario_matricula = ? AND livro_codigo = ? AND status = 'PENDENTE'";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, matriculaUsuario);
            stmt.setInt(2, codigoLivro);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao negar empréstimo.", e);
        }
    }

    /**
     * Registra a devolução de um livro emprestado.
     *
     * <p>Atualiza o empréstimo, libera o livro, registra eventual
     * multa e atualiza o saldo acumulado do usuário. A operação
     * também registra a auditoria dentro da mesma transação.</p>
     *
     * @param matriculaUsuario matrícula do usuário responsável
     * @param codigoLivro código identificador do livro devolvido
     * @param diasAtraso quantidade de dias de atraso
     * @param valorMulta valor da multa calculada
     * @param matriculaAdmin matrícula do administrador responsável
     * @throws RuntimeException caso não exista empréstimo ativo
     *         ou ocorra uma falha durante a transação
     */
    @Override
    public void registrarDevolucao(
            String matriculaUsuario,
            int codigoLivro,
            int diasAtraso,
            double valorMulta,
            String matriculaAdmin) {

        String sqlBuscaId = "SELECT id FROM emprestimos WHERE usuario_matricula = ? AND livro_codigo = ? AND status = 'APROVADO' LIMIT 1";
        String sqlDev = "UPDATE emprestimos SET status = 'DEVOLVIDO', data_devolucao = CURRENT_TIMESTAMP WHERE id = ?";
        String sqlLivro = "UPDATE livros SET disponivel = TRUE WHERE codigo = ?";
        String sqlMulta = "INSERT INTO multas (emprestimo_id, usuario_matricula, dias_atraso, valor, paga) VALUES (?, ?, ?, ?, FALSE)";
        String sqlUser = "UPDATE usuarios SET multa_acumulada = multa_acumulada + ? WHERE matricula = ?";
        String sqlAudit = "INSERT INTO auditoria (usuario_matricula, acao, detalhes) VALUES (?, 'DEVOLUCAO_LIVRO', ?)";

        Connection conn = null;

        try {
            conn = ConnectionFactory.getConnection();
            conn.setAutoCommit(false);

            int emprestimoId;

            try (PreparedStatement stmt = conn.prepareStatement(sqlBuscaId)) {
                stmt.setString(1, matriculaUsuario);
                stmt.setInt(2, codigoLivro);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Empréstimo ativo não encontrado.");
                    }

                    emprestimoId = rs.getInt("id");
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement(sqlDev)) {
                stmt.setInt(1, emprestimoId);
                stmt.executeUpdate();
            }

            try (PreparedStatement stmt = conn.prepareStatement(sqlLivro)) {
                stmt.setInt(1, codigoLivro);
                stmt.executeUpdate();
            }

            if (diasAtraso > 0 && valorMulta > 0) {
                try (PreparedStatement stmt = conn.prepareStatement(sqlMulta)) {
                    stmt.setInt(1, emprestimoId);
                    stmt.setString(2, matriculaUsuario);
                    stmt.setInt(3, diasAtraso);
                    stmt.setDouble(4, valorMulta);
                    stmt.executeUpdate();
                }

                try (PreparedStatement stmt = conn.prepareStatement(sqlUser)) {
                    stmt.setDouble(1, valorMulta);
                    stmt.setString(2, matriculaUsuario);
                    stmt.executeUpdate();
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement(sqlAudit)) {
                stmt.setString(1, matriculaAdmin);
                stmt.setString(2,
                        "Devolução livro " + codigoLivro
                                + " (usuário " + matriculaUsuario
                                + ") | Atraso: " + diasAtraso + " dias.");
                stmt.executeUpdate();
            }

            conn.commit();

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }

            throw new RuntimeException(
                    "Erro transacional ao registrar devolução.", e);

        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }
}
