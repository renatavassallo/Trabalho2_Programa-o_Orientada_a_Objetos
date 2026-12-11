
package biblioteca.infrastructure.persistence.mysql;

import biblioteca.domain.modelo.Livro;
import biblioteca.domain.repositorios.LivroRepository;
import biblioteca.infrastructure.persistence.connection.ConnectionFactory;
import biblioteca.infrastructure.persistence.mappers.LivroMapper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementação MySQL do repositório de livros.
 *
 * Realiza operações de cadastro, busca, listagem e atualização
 * da disponibilidade de livros por meio de JDBC.
 */
public class MySqlLivroRepository implements LivroRepository {

    /**
     * Insere um livro no banco de dados.
     *
     * @param livro livro que será persistido
     * @throws RuntimeException caso ocorra um erro de acesso ao banco
     */
    @Override
    public void salvar(Livro livro) {
        String sql = "INSERT INTO livros (codigo, titulo, autor, disponivel) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, livro.getCodigo());
            stmt.setString(2, livro.getTitulo());
            stmt.setString(3, livro.getAutor());
            stmt.setBoolean(4, livro.isDisponivel());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar livro código: " + livro.getCodigo(), e);
        }
    }

    /**
     * Busca um livro pelo código identificador.
     *
     * @param codigo código do livro procurado
     * @return Optional com o livro encontrado ou vazio quando não existir
     * @throws RuntimeException caso ocorra um erro de acesso ao banco
     */
    @Override
    public Optional<Livro> buscarPorCodigo(int codigo) {
        String sql = "SELECT * FROM livros WHERE codigo = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, codigo);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(LivroMapper.fromResultSet(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar livro código: " + codigo, e);
        }
    }

    /**
     * Recupera todos os livros cadastrados, ordenados pelo título.
     *
     * @return lista de livros encontrados
     * @throws RuntimeException caso ocorra um erro de acesso ao banco
     */
    @Override
    public List<Livro> listarTodos() {
        String sql = "SELECT * FROM livros ORDER BY titulo ASC";
        List<Livro> livros = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                livros.add(LivroMapper.fromResultSet(rs));
            }
            return livros;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar livros.", e);
        }
    }

    /**
     * Atualiza no banco o estado de disponibilidade de um livro.
     *
     * @param codigo código identificador do livro
     * @param disponivel novo estado de disponibilidade
     * @throws RuntimeException caso ocorra um erro de acesso ao banco
     */
    @Override
    public void atualizarDisponibilidade(int codigo, boolean disponivel) {
        String sql = "UPDATE livros SET disponivel = ? WHERE codigo = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBoolean(1, disponivel);
            stmt.setInt(2, codigo);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar disponibilidade do livro: " + codigo, e);
        }
    }
}
