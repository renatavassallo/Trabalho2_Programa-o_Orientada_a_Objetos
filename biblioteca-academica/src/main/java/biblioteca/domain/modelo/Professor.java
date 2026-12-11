
package biblioteca.domain.modelo;

/**
 * Representa um professor cadastrado no sistema da biblioteca.
 */
public class Professor extends Pessoa {

    /**
     * Cria um professor a partir de sua senha original.
     *
     * @param matricula matrícula do professor
     * @param nome nome do professor
     * @param senha senha original
     */
    public Professor(String matricula, String nome, String senha) {
        super(matricula, nome, senha);
    }

    /**
     * Reconstrói um professor com um hash já armazenado.
     *
     * @param matricula matrícula do professor
     * @param nome nome do professor
     * @param senhaHash hash BCrypt existente
     * @param hashExistente indica que a senha já está protegida
     */
    public Professor(
            String matricula,
            String nome,
            String senhaHash,
            boolean hashExistente) {
        super(matricula, nome, senhaHash, hashExistente);
    }

    /**
     * Retorna o limite de empréstimos do professor.
     *
     * @return cinco empréstimos
     */
    @Override
    public int limiteEmprestimos() {
        return 5;
    }

    /**
     * Retorna a descrição do professor.
     *
     * @return descrição do professor
     */
    @Override
    public String detalhesUsuario() {
        return "Professor: " + getNome();
    }

    /**
     * Retorna o prazo de empréstimo do professor.
     *
     * @return quinze dias
     */
    @Override
    public int getDiasEmprestimo() {
        return 15;
    }
}
