package br.edu.biblioteca.infrastructure.security;

import br.edu.biblioteca.application.ports.PasswordHasher;
import org.mindrot.jbcrypt.BCrypt;

/** Implementa a protecao de senhas utilizando BCrypt. */
public class BCryptPasswordHasher implements PasswordHasher {

    private static final int FATOR_CUSTO = 12;

    @Override
    public String gerarHash(String senha) {
        if (senha == null || senha.isBlank()) {
            throw new IllegalArgumentException(
                "Senha obrigatoria."
            );
        }

        return BCrypt.hashpw(
            senha, BCrypt.gensalt(FATOR_CUSTO)
        );
    }

    @Override
    public boolean confere(String senha, String hash) {
        if (senha == null || hash == null) {
            return false;
        }

        try {
            return BCrypt.checkpw(senha, hash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
