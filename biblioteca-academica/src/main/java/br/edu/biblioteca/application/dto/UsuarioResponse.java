package br.edu.biblioteca.application.dto;

import br.edu.biblioteca.domain.entities.Pessoa;
import br.edu.biblioteca.domain.enums.TipoUsuario;

/**
 * Dados de um usuário que podem ser exibidos pela interface, sem expor a senha.
 *
 * @param matricula matrícula do usuário
 * @param nome      nome completo
 * @param tipo      perfil de acesso
 */
public record UsuarioResponse(String matricula, String nome, TipoUsuario tipo) {

    /**
     * Converte uma entidade em sua representação de saída.
     *
     * @param usuario entidade de origem
     * @return resposta equivalente, sem dados sensíveis
     */
    public static UsuarioResponse de(Pessoa usuario) {
        return new UsuarioResponse(usuario.getMatricula(), usuario.getNome(), usuario.getTipo());
    }
}
