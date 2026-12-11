package br.edu.biblioteca.domain.entities;

import br.edu.biblioteca.domain.enums.TipoUsuario;
import java.math.BigDecimal;

/** Representa o perfil Administrador da biblioteca. */
public class Administrador extends Pessoa {

    /**
     * Inicializa um usuário do perfil Administrador.
     * @param matricula matrícula do usuário
     * @param nome nome do usuário
     * @param senhaHash hash da senha
     */
    public Administrador(String matricula, String nome, String senhaHash) {
        super(matricula, nome, senhaHash);
    }

    @Override
    public TipoUsuario getTipo() {
        return TipoUsuario.ADMINISTRADOR;
    }

    @Override
    public int limiteEmprestimos() {
        return 0;
    }

    @Override
    public int getDiasEmprestimo() {
        return 0;
    }

    @Override
    public BigDecimal taxaMultaDiaria() {
        return new BigDecimal("0.00");
    }
}
