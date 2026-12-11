package br.edu.biblioteca.application.dto;

/**
 * Dados necessários para cadastrar um livro no acervo.
 *
 * @param matriculaAdministrador matrícula de quem executa o cadastro (precisa ser administrador)
 * @param codigo                 código único do livro
 * @param titulo                 título
 * @param autor                  autor
 */
public record CadastroLivroRequest(
        String matriculaAdministrador,
        int codigo,
        String titulo,
        String autor) {
}
