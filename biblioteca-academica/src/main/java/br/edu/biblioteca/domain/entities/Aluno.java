package br.edu.biblioteca.domain.entities;

import br.edu.biblioteca.domain.enums.TipoUsuario;
import java.math.BigDecimal;

/** Representa o perfil Aluno da biblioteca. */
public class Aluno extends Pessoa {

    /**
     * Inicializa um usuário do perfil Aluno.
     * @param matricula matrícula do usuário
     * @param nome nome do usuário
     * @param senhaHash hash da senha
     */
    public Aluno(String matricula, String nome, String senhaHash) {
        super(matricula, nome, senhaHash);
    }

    @Override
    public TipoUsuario getTipo() {
        return TipoUsuario.ALUNO;
    }

    @Override
    public int limiteEmprestimos() {
        return 3;
    }

    @Override
    public int getDiasEmprestimo() {
        return 7;
    }

    @Override
    public BigDecimal taxaMultaDiaria() {
        return new BigDecimal("0.05");
    }
}
