package br.edu.biblioteca.application.usecases.emprestimo;

import br.edu.biblioteca.application.dto.EmprestimoResponse;
import br.edu.biblioteca.application.ports.EmprestimoRepository;

import java.util.List;

/**
 * Caso de uso: consultar os empréstimos de um usuário.
 */
public class ListarMeusEmprestimos {

    private final EmprestimoRepository emprestimos;

    /**
     * Cria o caso de uso com os repositórios e serviços de que depende.
     *
     * @param emprestimos repositório de empréstimos
     */
    public ListarMeusEmprestimos(EmprestimoRepository emprestimos) {
        this.emprestimos = emprestimos;
    }

    /**
     * Lista todos os empréstimos de um usuário, de qualquer situação.
     *
     * @param matriculaUsuario matrícula do usuário
     * @return empréstimos do usuário, vazia se não houver nenhum
     */
    public List<EmprestimoResponse> executar(String matriculaUsuario) {
        return emprestimos.listarPorUsuario(matriculaUsuario).stream()
                .map(EmprestimoResponse::de)
                .toList();
    }
}
