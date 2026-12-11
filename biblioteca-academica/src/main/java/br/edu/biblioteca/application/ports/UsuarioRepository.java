package br.edu.biblioteca.application.ports;

import br.edu.biblioteca.domain.entities.Pessoa;
import java.util.Optional;

/** Contrato de persistencia de usuarios. */
public interface UsuarioRepository {

    /**
     * Persiste um novo registro de usuario.
     * @param usuario entidade a persistir
     */
    void salvar(Pessoa usuario);

    /**
     * Busca um registro pelo identificador.
     * @param matricula identificador consultado
     * @return entidade encontrada ou Optional vazio
     */
    Optional<Pessoa> buscarPorMatricula(String matricula);

    /**
     * Verifica se existe um registro com o identificador informado.
     * @param matricula identificador consultado
     * @return true se existir
     */
    boolean existePorMatricula(String matricula);
}
