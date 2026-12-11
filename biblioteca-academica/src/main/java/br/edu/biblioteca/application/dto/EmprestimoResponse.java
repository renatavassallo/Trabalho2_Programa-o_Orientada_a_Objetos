package br.edu.biblioteca.application.dto;

import br.edu.biblioteca.domain.entities.Emprestimo;
import br.edu.biblioteca.domain.enums.StatusEmprestimo;

import java.time.LocalDate;

/**
 * Representação de um empréstimo para exibição.
 *
 * @param id                     identificador do empréstimo
 * @param matriculaUsuario       matrícula de quem solicitou
 * @param nomeUsuario            nome de quem solicitou
 * @param codigoLivro            código do livro
 * @param tituloLivro            título do livro
 * @param status                 situação atual do empréstimo
 * @param dataPrevistaDevolucao  prazo de devolução; {@code null} enquanto não aprovado
 * @param diasDeAtraso           dias de atraso até hoje; zero quando não há atraso
 */
public record EmprestimoResponse(
        int id,
        String matriculaUsuario,
        String nomeUsuario,
        int codigoLivro,
        String tituloLivro,
        StatusEmprestimo status,
        LocalDate dataPrevistaDevolucao,
        long diasDeAtraso) {

    /**
     * Converte uma entidade em sua representação de saída.
     *
     * @param emprestimo entidade de origem
     * @return resposta equivalente
     */
    public static EmprestimoResponse de(Emprestimo emprestimo) {
        return new EmprestimoResponse(
                emprestimo.getId(),
                emprestimo.getUsuario().getMatricula(),
                emprestimo.getUsuario().getNome(),
                emprestimo.getLivro().getCodigo(),
                emprestimo.getLivro().getTitulo(),
                emprestimo.getStatus(),
                emprestimo.getDataPrevistaDevolucao(),
                emprestimo.diasDeAtraso());
    }
}
