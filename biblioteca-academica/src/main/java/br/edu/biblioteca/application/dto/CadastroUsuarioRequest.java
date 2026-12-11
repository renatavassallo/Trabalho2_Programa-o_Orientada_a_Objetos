package br.edu.biblioteca.application.dto;

import br.edu.biblioteca.domain.enums.TipoUsuario;

/**
 * Dados necessários para cadastrar um novo usuário.
 *
 * @param matriculaAdministrador matrícula de quem executa o cadastro (precisa ser administrador)
 * @param tipo                   perfil do novo usuário
 * @param matricula              matrícula do novo usuário
 * @param nome                   nome completo
 * @param senha                  senha inicial em texto puro
 */
public record CadastroUsuarioRequest(
        String matriculaAdministrador,
        TipoUsuario tipo,
        String matricula,
        String nome,
        String senha) {
}
