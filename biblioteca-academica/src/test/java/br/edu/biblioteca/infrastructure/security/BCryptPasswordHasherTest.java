package br.edu.biblioteca.infrastructure.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BCryptPasswordHasherTest {

    private final BCryptPasswordHasher hasher =
        new BCryptPasswordHasher();

    @Test
    void senhaNaoArmazenadaEmTextoPuro() {
        String senha = "Teste123";
        String hash = hasher.gerarHash(senha);

        assertNotEquals(senha, hash);
        assertEquals(60, hash.length());
        assertTrue(hash.startsWith("$2a$12$"));
    }

    @Test
    void aceitaSenhaCorreta() {
        String hash = hasher.gerarHash("Teste123");

        assertTrue(hasher.confere("Teste123", hash));
    }

    @Test
    void rejeitaSenhaIncorreta() {
        String hash = hasher.gerarHash("Teste123");

        assertFalse(hasher.confere("SenhaErrada", hash));
    }

    @Test
    void mesmaSenhaProduzHashesDiferentes() {
        String primeiro = hasher.gerarHash("Teste123");
        String segundo = hasher.gerarHash("Teste123");

        assertNotEquals(primeiro, segundo);
        assertTrue(hasher.confere("Teste123", primeiro));
        assertTrue(hasher.confere("Teste123", segundo));
    }

    @Test
    void rejeitaGeracaoComSenhaNula() {
        assertThrows(IllegalArgumentException.class,
            () -> hasher.gerarHash(null));
    }

    @Test
    void rejeitaGeracaoComSenhaVazia() {
        assertThrows(IllegalArgumentException.class,
            () -> hasher.gerarHash("   "));
    }

    @Test
    void rejeitaCredenciaisNulas() {
        assertFalse(hasher.confere(null, "hash"));
        assertFalse(hasher.confere("Teste123", null));
    }

    @Test
    void rejeitaHashInvalido() {
        assertFalse(hasher.confere("Teste123", "hash-invalido"));
    }
}