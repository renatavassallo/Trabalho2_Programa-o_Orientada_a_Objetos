package biblioteca;

import biblioteca.domain.modelo.Aluno;
import biblioteca.domain.modelo.Livro;
import biblioteca.domain.modelo.Pessoa;
import biblioteca.domain.repositorios.LivroRepository;
import biblioteca.domain.repositorios.UsuarioRepository;
import biblioteca.infrastructure.persistence.mysql.MySqlLivroRepository;
import biblioteca.infrastructure.persistence.mysql.MySqlUsuarioRepository;
import biblioteca.interfacegrafica.TelaBiblioteca;

import javax.swing.SwingUtilities;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        UsuarioRepository usuarioRepo = new MySqlUsuarioRepository();
        LivroRepository livroRepo = new MySqlLivroRepository();

        System.out.println("=== 1. USUÁRIOS CARREGADOS DO BANCO ===");
        List<Pessoa> usuarios = usuarioRepo.listarTodos();
        usuarios.forEach(u -> System.out.println(u.detalhesUsuario() + " | Matrícula: " + u.getMatricula()));

        System.out.println("\n=== 2. LIVROS CARREGADOS DO BANCO ===");
        List<Livro> livros = livroRepo.listarTodos();
        livros.forEach(l -> System.out.println("[" + l.getCodigo() + "] " + l.getTitulo() + " - Disponível: " + l.isDisponivel()));

        if (usuarioRepo.buscarPorMatricula("2026999").isEmpty()) {
            usuarioRepo.salvar(new Aluno("2026999", "Aluno Teste Banco", "1234"));
        }

        SwingUtilities.invokeLater(() -> new TelaBiblioteca());
    }
}