
package biblioteca.seguranca;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Serviço responsável pela proteção e verificação de senhas.
 */
public class SenhaService {

    /**
     * Gera um hash BCrypt para uma senha.
     *
     * @param senha senha original
     * @return hash BCrypt
     */
    public String gerarHash(String senha) {
        if (senha == null || senha.isBlank()) {
            throw new IllegalArgumentException(
                "A senha não pode ser vazia."
            );
        }

        return BCrypt.hashpw(senha, BCrypt.gensalt(12));
    }

    /**
     * Verifica uma senha contra um hash BCrypt.
     *
     * @param senhaDigitada senha informada
     * @param senhaHash hash armazenado
     * @return true se a senha corresponder ao hash
     */
    public boolean verificarSenha(
            String senhaDigitada,
            String senhaHash) {

        if (senhaDigitada == null || senhaHash == null) {
            return false;
        }

        try {
            return BCrypt.checkpw(senhaDigitada, senhaHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
