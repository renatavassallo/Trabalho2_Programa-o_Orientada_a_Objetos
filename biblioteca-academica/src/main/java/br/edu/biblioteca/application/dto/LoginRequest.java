package br.edu.biblioteca.application.dto;

/**
 * Credenciais informadas por quem deseja entrar no sistema.
 *
 * @param matricula matrícula do usuário
 * @param senha     senha em texto puro, usada apenas para conferência
 */
public record LoginRequest(String matricula, String senha) {
}
