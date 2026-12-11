
package biblioteca.domain.modelo;

/**
 * Representa um aluno cadastrado no sistema da biblioteca.
 */
public class Aluno extends Pessoa {

    /**
     * Cria um aluno a partir de uma senha original.
     *
     * @param matricula matrícula do aluno
     * @param nome nome do aluno
     * @param senha senha original
     */
    public Aluno(String matricula, String nome, String senha) {
        super(matricula, nome, senha);
    }

    /**
     * Reconstrói um aluno a partir de dados persistidos.
     *
     * @param matricula matrícula do aluno
     * @param nome nome do aluno
     * @param senhaHash hash BCrypt armazenado
     * @param hashExistente indica que a senha já está protegida
     */
    public Aluno(
            String matricula,
            String nome,
            String senhaHash,
            boolean hashExistente) {
        super(matricula, nome, senhaHash, hashExistente);
    }

    /**
     * @return limite de três empréstimos
     */
    @Override
    public int limiteEmprestimos() {
        return 3;
    }

    /**
     * @return descrição do aluno
     */
    @Override
    public String detalhesUsuario() {
        return "Aluno: " + getNome();
    }

    /**
     * @return prazo de sete dias
     */
    @Override
    public int getDiasEmprestimo() {
        return 7;
    }
}
