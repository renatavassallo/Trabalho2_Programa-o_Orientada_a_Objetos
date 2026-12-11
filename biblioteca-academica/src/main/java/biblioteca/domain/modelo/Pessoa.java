
package biblioteca.domain.modelo;

import biblioteca.seguranca.SenhaService;

/**
 * Representa uma pessoa cadastrada no sistema da biblioteca.
 *
 * Armazena os dados do usuário e protege sua senha
 * utilizando o algoritmo BCrypt.
 */
public abstract class Pessoa {

    private final String matricula;
    private final String nome;
    private final String senhaHash;

    private double multaAcumulada;

    private static final SenhaService SENHA_SERVICE =
            new SenhaService();

    /**
     * Cria uma pessoa a partir de sua senha original.
     *
     * @param matricula matrícula do usuário
     * @param nome nome do usuário
     * @param senha senha original do usuário
     */
    public Pessoa(String matricula, String nome, String senha) {
        this(matricula, nome, senha, false);
    }

    /**
     * Cria uma pessoa a partir de uma senha original
     * ou de um hash BCrypt já armazenado.
     *
     * @param matricula matrícula do usuário
     * @param nome nome do usuário
     * @param senhaOuHash senha original ou hash BCrypt
     * @param hashExistente indica se o valor já é um hash
     * @throws IllegalArgumentException se os dados forem inválidos
     */
    protected Pessoa(
            String matricula,
            String nome,
            String senhaOuHash,
            boolean hashExistente) {

        if (matricula == null || matricula.isBlank()) {
            throw new IllegalArgumentException(
                    "Matrícula inválida.");
        }

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "Nome inválido.");
        }

        this.matricula = matricula;
        this.nome = nome;

        if (hashExistente) {
            if (senhaOuHash == null ||
                    !senhaOuHash.matches(
                        "^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$")) {
                throw new IllegalArgumentException(
                        "Hash BCrypt inválido.");
            }

            this.senhaHash = senhaOuHash;
        } else {
            this.senhaHash =
                    SENHA_SERVICE.gerarHash(senhaOuHash);
        }

        this.multaAcumulada = 0.0;
    }

    /**
     * @return matrícula do usuário
     */
    public String getMatricula() {
        return matricula;
    }

    /**
     * @return nome do usuário
     */
    public String getNome() {
        return nome;
    }

    /**
     * Retorna o hash BCrypt da senha.
     *
     * @return hash armazenado
     */
    public String getSenhaHash() {
        return senhaHash;
    }

    /**
     * Mantém compatibilidade com o repositório JDBC.
     * Não retorna a senha original.
     *
     * @return hash BCrypt da senha
     */
    public String getSenha() {
        return senhaHash;
    }

    /**
     * Verifica se a senha informada está correta.
     *
     * @param senhaDigitada senha informada no login
     * @return true se a senha corresponder ao hash
     */
    public boolean verificarSenha(String senhaDigitada) {
        return SENHA_SERVICE.verificarSenha(
                senhaDigitada, senhaHash);
    }

    /**
     * @return valor acumulado de multas
     */
    public double getMultaAcumulada() {
        return multaAcumulada;
    }

    /**
     * Adiciona uma multa ao usuário.
     *
     * @param valor valor a adicionar
     */
    public void adicionarMulta(double valor) {
        this.multaAcumulada += valor;
    }

    /**
     * Zera as multas acumuladas.
     */
    public void zerarMulta() {
        this.multaAcumulada = 0.0;
    }

    /**
     * @return limite de empréstimos permitido
     */
    public abstract int limiteEmprestimos();

    /**
     * @return descrição do usuário
     */
    public abstract String detalhesUsuario();

    /**
     * @return prazo de empréstimo em dias
     */
    public abstract int getDiasEmprestimo();
}
