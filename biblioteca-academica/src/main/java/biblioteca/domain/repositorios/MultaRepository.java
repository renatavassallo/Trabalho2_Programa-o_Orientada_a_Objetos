
package biblioteca.domain.repositorios;

/**
 * Define as operações de persistência relacionadas
 * ao pagamento e à quitação de multas dos usuários.
 */
public interface MultaRepository {

    /**
     * Registra a quitação das multas pendentes de um usuário
     * e identifica o administrador responsável pela operação.
     *
     * @param matriculaUsuario matrícula do usuário
     * @param matriculaAdmin matrícula do administrador responsável
     */
    void quitarMultasUsuario(
            String matriculaUsuario,
            String matriculaAdmin);
}
