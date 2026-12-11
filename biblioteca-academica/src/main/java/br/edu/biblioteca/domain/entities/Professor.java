package br.edu.biblioteca.domain.entities;

import br.edu.biblioteca.domain.enums.TipoUsuario;
import java.math.BigDecimal;

/** Representa o perfil Professor da biblioteca. */
public class Professor extends Pessoa {

    /**
     * Inicializa um usuário do perfil Professor.
     * @param matricula matrícula do usuário
     * @param nome nome do usuário
     * @param senhaHash hash da senha
     */
    public Professor(String matricula, String nome, String senhaHash) {
        super(matricula, nome, senhaHash);
    }

    @Override
    public TipoUsuario getTipo() {
        return TipoUsuario.PROFESSOR;
    }

    @Override
    public int limiteEmprestimos() {
        return 5;
    }

    @Override
    public int getDiasEmprestimo() {
        return 15;
    }

    @Override
    public BigDecimal taxaMultaDiaria() {
        return new BigDecimal("0.10");
    }
}
