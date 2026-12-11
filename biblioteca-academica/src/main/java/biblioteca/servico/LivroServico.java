package biblioteca.servico;

import biblioteca.domain.excecao.*;
import biblioteca.domain.modelo.Livro;

import java.util.ArrayList;
import java.util.List;

public class LivroServico {

    private List<Livro> livros;

    public LivroServico() {
        this.livros = new ArrayList<>();
    }

    public boolean cadastrarLivro(Livro livro) throws LivroInvalidoExcecao {

        if (livro.getCodigo() <= 0) {
            throw new LivroInvalidoExcecao(
                "O código do livro deve ser maior que zero."
            );
        }

        if (livro.getTitulo() == null || livro.getTitulo().trim().isEmpty()) {
            throw new LivroInvalidoExcecao(
                "O título do livro não pode estar vazio."
            );
        }

        if (livro.getAutor() == null || livro.getAutor().trim().isEmpty()) {
            throw new LivroInvalidoExcecao(
                "O autor do livro não pode estar vazio."
            );
        }

        for (Livro livroCadastrado : livros) {
            if (livroCadastrado.getCodigo() == livro.getCodigo()) {
                return false;
            }
        }

        livros.add(livro);
        return true;
    }

    public List<Livro> listarLivros() {
        return livros;
    }

    public Livro buscarLivroPorCodigo(int codigo) {

        for (Livro livro : livros) {
            if (livro.getCodigo() == codigo) {
                return livro;
            }
        }

        return null;
    }

    public List<Livro> buscarLivrosPorTitulo(String titulo) {

        List<Livro> livrosEncontrados = new ArrayList<>();

        for (Livro livro : livros) {

            if (livro.getTitulo()
                    .toLowerCase()
                    .contains(titulo.toLowerCase())) {

                livrosEncontrados.add(livro);
            }
        }

        return livrosEncontrados;
    }

    public List<Livro> listarLivrosDisponiveis() {

        List<Livro> livrosDisponiveis = new ArrayList<>();

        for (Livro livro : livros) {

            if (livro.isDisponivel()) {
                livrosDisponiveis.add(livro);
            }
        }

        return livrosDisponiveis;
    }
}