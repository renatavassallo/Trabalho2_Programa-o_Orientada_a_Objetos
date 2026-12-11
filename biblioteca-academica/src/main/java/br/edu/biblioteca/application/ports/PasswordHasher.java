package br.edu.biblioteca.application.ports;

/** Abstrai o mecanismo de protecao de senhas. */
public interface PasswordHasher {

    /**
     * Gera uma representação protegida da senha.
     * @param senha senha original
     * @return hash gerado
     */
    String gerarHash(String senha);

    /**
     * Verifica se a senha corresponde ao hash.
     * @param senha senha informada
     * @param hash hash armazenado
     * @return true se corresponder
     */
    boolean confere(String senha, String hash);
}
