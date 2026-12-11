package br.edu.biblioteca.application.usecases.usuario;

import br.edu.biblioteca.application.ports.UsuarioRepository;
import br.edu.biblioteca.domain.enums.TipoUsuario;
import br.edu.biblioteca.domain.exceptions.RegraNegocioException;

/**
 * Regra de autorização: apenas administradores executam operações administrativas.
 */
public class ExigirAdministrador {

    private final UsuarioRepository usuarios;

    /**
     * Cria a regra de autorização usando o repositório de usuários.
     *
     * @param usuarios repositório usado para consultar o perfil de quem executa a operação
     */
    public ExigirAdministrador(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    /**
     * Confirma que a matrícula informada pertence a um administrador.
     *
     * @param matricula matrícula de quem executa a operação
     * @throws RegraNegocioException se o usuário não existir ou não for administrador
     */
    public void verificar(String matricula) throws RegraNegocioException {
        boolean administrador = usuarios.buscarPorMatricula(matricula)
                .map(usuario -> usuario.getTipo() == TipoUsuario.ADMINISTRADOR)
                .orElse(false);
        if (!administrador) {
            throw new RegraNegocioException("Apenas administradores podem executar esta operação.");
        }
    }
}
