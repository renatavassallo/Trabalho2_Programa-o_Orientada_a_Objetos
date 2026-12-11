package br.edu.biblioteca.domain.entities;

import br.edu.biblioteca.domain.enums.TipoUsuario;
import br.edu.biblioteca.domain.exceptions.RegraNegocioException;
import java.math.BigDecimal;

/** Representa um usuario da biblioteca. */
public abstract class Pessoa {

    private final String matricula;
    private final String nome;
    private final String senhaHash;

    /**
     * Inicializa os dados de identificação e o hash do usuário.
     * @param matricula matrícula não vazia
     * @param nome nome não vazio
     * @param senhaHash hash não vazio
     * @throws RegraNegocioException se algum dado obrigatório estiver ausente
     */
    protected Pessoa(String matricula, String nome, String senhaHash) {
        if (matricula == null || matricula.isBlank()) {
            throw new RegraNegocioException("Matricula invalida.");
        }

        if (nome == null || nome.isBlank()) {
            throw new RegraNegocioException("Nome invalido.");
        }

        if (senhaHash == null || senhaHash.isBlank()) {
            throw new RegraNegocioException("Hash da senha invalido.");
        }

        this.matricula = matricula;
        this.nome = nome;
        this.senhaHash = senhaHash;
    }

    /**
     * Consulta a matrícula do usuário.
     * @return a matrícula do usuário
     */
    public String getMatricula() {
        return matricula;
    }

    /**
     * Consulta o nome do usuário.
     * @return o nome do usuário
     */
    public String getNome() {
        return nome;
    }

    /**
     * Consulta o hash armazenado da senha.
     * @return o hash armazenado da senha
     */
    public String getSenhaHash() {
        return senhaHash;
    }

    /**
     * Consulta o perfil do usuário.
     * @return o perfil do usuário
     */
    public abstract TipoUsuario getTipo();

    /**
     * Consulta o limite de empréstimos do perfil.
     * @return o limite de empréstimos do perfil
     */
    public abstract int limiteEmprestimos();

    /**
     * Consulta o prazo de empréstimo em dias.
     * @return o prazo de empréstimo em dias
     */
    public abstract int getDiasEmprestimo();

    /**
     * Consulta a taxa diária de acréscimo da multa.
     * @return a taxa diária de acréscimo da multa
     */
    public abstract BigDecimal taxaMultaDiaria();
}
