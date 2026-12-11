package biblioteca.domain.modelo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Testa os dados e o controle de disponibilidade da entidade Livro. */
class LivroTest {
    /** Verifica os dados iniciais e a disponibilidade de um livro novo. */
    @Test void livroNovoComecaDisponivel() {
        Livro l = new Livro(501, "Java", "Deitel");
        assertEquals(501, l.getCodigo());
        assertEquals("Java", l.getTitulo());
        assertEquals("Deitel", l.getAutor());
        assertTrue(l.isDisponivel());
    }

    /** Verifica que emprestar torna o livro indisponível. */
    @Test void emprestarTornaLivroIndisponivel() {
        Livro l = new Livro(502, "POO", "Autor");
        l.emprestar();
        assertFalse(l.isDisponivel());
    }

    /** Verifica que devolver torna o livro disponível novamente. */
    @Test void devolverTornaLivroDisponivel() {
        Livro l = new Livro(503, "Java Avançado", "Autor");
        l.emprestar();
        l.devolver();
        assertTrue(l.isDisponivel());
    }

    /** Verifica o setter público de disponibilidade. */
    @Test void disponibilidadePodeSerAlterada() {
        Livro l = new Livro(504, "Banco de Dados", "Autor");
        l.setDisponivel(false);
        assertFalse(l.isDisponivel());
        l.setDisponivel(true);
        assertTrue(l.isDisponivel());
    }
}
