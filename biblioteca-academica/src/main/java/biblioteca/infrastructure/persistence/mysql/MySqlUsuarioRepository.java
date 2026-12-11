
package biblioteca.infrastructure.persistence.mysql;

import biblioteca.domain.modelo.Administrador;
import biblioteca.domain.modelo.Pessoa;
import biblioteca.domain.modelo.Professor;
import biblioteca.domain.repositorios.UsuarioRepository;
import biblioteca.infrastructure.persistence.connection.ConnectionFactory;
import biblioteca.infrastructure.persistence.mappers.UsuarioMapper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementação MySQL do repositório de usuários.
 *
 * <p>Responsável por persistir, consultar e atualizar os dados
 * dos usuários cadastrados no sistema da biblioteca.</p>
 *
 * <p>Trabalha com diferentes tipos de usuários por meio da
 * abstração Pessoa e utiliza JDBC para comunicação com o banco.</p>
 */
public class MySqlUsuarioRepository implements UsuarioRepository {

    /**
     * Insere um usuário no banco de dados.
     *
     * <p>O tipo do usuário é determinado pela sua classe concreta.
     * A senha persistida corresponde ao hash BCrypt armazenado
     * na entidade.</p>
     *
     * @param usuario usuário que será persistido
     * @throws RuntimeException caso ocorra um erro de acesso ao banco
     */
    @Override
    public void salvar(Pessoa usuario) {
        String sql = "INSERT INTO usuarios (matricula, nome, senha, tipo, multa_acumulada) VALUES (?, ?, ?, ?, ?)";
        String tipo = (usuario instanceof Administrador) ? "ADMINISTRADOR"
                : (usuario instanceof Professor) ? "PROFESSOR" : "ALUNO";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, usuario.getMatricula());
            stmt.setString(2, usuario.getNome());
            stmt.setString(3, usuario.getSenha());
            stmt.setString(4, tipo);
            stmt.setDouble(5, usuario.getMultaAcumulada());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar usuário: " + usuario.getMatricula(), e);
        }
    }

    /**
     * Busca um usuário pela matrícula.
     *
     * <p>Os dados recuperados são convertidos em uma entidade
     * por meio do UsuarioMapper.</p>
     *
     * @param matricula matrícula do usuário procurado
     * @return Optional contendo o usuário encontrado ou vazio
     *         caso não exista registro correspondente
     * @throws RuntimeException caso ocorra um erro de acesso ao banco
     */
    @Override
    public Optional<Pessoa> buscarPorMatricula(String matricula) {
        String sql = "SELECT * FROM usuarios WHERE matricula = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, matricula);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(UsuarioMapper.fromResultSet(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar usuário por matrícula: " + matricula, e);
        }
    }

    /**
     * Recupera todos os usuários cadastrados no sistema.
     *
     * <p>Os registros são ordenados pelo nome e convertidos
     * em entidades por meio do UsuarioMapper.</p>
     *
     * @return lista de usuários cadastrados
     * @throws RuntimeException caso ocorra um erro de acesso ao banco
     */
    @Override
    public List<Pessoa> listarTodos() {
        String sql = "SELECT * FROM usuarios ORDER BY nome";
        List<Pessoa> lista = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(UsuarioMapper.fromResultSet(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar usuários.", e);
        }
    }

    /**
     * Atualiza o valor de multa acumulada de um usuário.
     *
     * @param matricula matrícula do usuário
     * @param novaMulta novo valor da multa acumulada
     * @throws RuntimeException caso ocorra um erro de acesso ao banco
     */
    @Override
    public void atualizarMulta(String matricula, double novaMulta) {
        String sql = "UPDATE usuarios SET multa_acumulada = ? WHERE matricula = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, novaMulta);
            stmt.setString(2, matricula);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar multa do usuário: " + matricula, e);
        }
    }
}
