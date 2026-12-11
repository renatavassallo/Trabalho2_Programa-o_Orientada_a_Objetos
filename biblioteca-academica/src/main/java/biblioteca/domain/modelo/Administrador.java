
package biblioteca.domain.modelo;

/**
 * Representa um administrador do sistema de biblioteca.
 *
 * O administrador possui responsabilidades de gerenciamento
 * e não realiza empréstimos de livros.
 */
public class Administrador extends Pessoa {

    /**
     * Cria um administrador utilizando sua senha original.
     *
     * @param matricula matrícula do administrador
     * @param nome nome do administrador
     * @param senha senha original
     */
    public Administrador(String matricula, String nome, String senha) {
        super(matricula, nome, senha);
    }

    /**
     * Reconstrói um administrador a partir de um hash existente.
     *
     * @param matricula matrícula do administrador
     * @param nome nome do administrador
     * @param senhaHash hash BCrypt armazenado
     * @param hashExistente indica que o hash já existe
     */
    public Administrador(
            String matricula,
            String nome,
            String senhaHash,
            boolean hashExistente) {
        super(matricula, nome, senhaHash, hashExistente);
    }

    /**
     * Retorna o limite de empréstimos do administrador.
     *
     * @return zero, pois administradores não realizam empréstimos
     */
    @Override
    public int limiteEmprestimos() {
        return 0;
    }

    /**
     * Retorna a descrição do administrador.
     *
     * @return descrição contendo o nome do administrador
     */
    @Override
    public String detalhesUsuario() {
        return "Administrador: " + getNome();
    }

    /**
     * Retorna o prazo de empréstimos do administrador.
     *
     * @return zero dias
     */
    @Override
    public int getDiasEmprestimo() {
        return 0;
    }
}
