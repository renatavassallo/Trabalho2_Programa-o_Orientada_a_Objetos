package br.edu.biblioteca.application.ports;

import br.edu.biblioteca.domain.entities.Emprestimo;
import br.edu.biblioteca.domain.enums.StatusEmprestimo;
import java.util.List;
import java.util.Optional;

/** Contrato de persistencia de emprestimos. */
public interface EmprestimoRepository {

    /**
     * Persiste um novo registro de emprestimo.
     * @param emprestimo entidade a persistir
     */
    void salvar(Emprestimo emprestimo);

    /**
     * Atualiza um registro existente.
     * @param emprestimo entidade com os dados atualizados
     */
    void atualizar(Emprestimo emprestimo);

    /**
     * Busca um registro pelo identificador.
     * @param id identificador consultado
     * @return entidade encontrada ou Optional vazio
     */
    Optional<Emprestimo> buscarPorId(int id);

    /**
     * Consulta empréstimos de um usuário.
     * @param matricula matrícula consultada
     * @return empréstimos associados
     */
    List<Emprestimo> listarPorUsuario(String matricula);

    /**
     * Consulta empréstimos por estado.
     * @param status estado consultado
     * @return empréstimos correspondentes
     */
    List<Emprestimo> listarPorStatus(StatusEmprestimo status);
}
