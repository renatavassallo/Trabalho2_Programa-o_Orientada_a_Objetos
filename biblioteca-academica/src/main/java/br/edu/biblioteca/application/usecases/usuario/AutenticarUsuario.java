package br.edu.biblioteca.application.usecases.usuario;

import br.edu.biblioteca.application.dto.LoginRequest;
import br.edu.biblioteca.application.dto.UsuarioResponse;
import br.edu.biblioteca.application.ports.AuditoriaPort;
import br.edu.biblioteca.application.ports.PasswordHasher;
import br.edu.biblioteca.application.ports.UsuarioRepository;
import br.edu.biblioteca.application.usecases.Validacoes;
import br.edu.biblioteca.domain.entities.Pessoa;
import br.edu.biblioteca.domain.exceptions.RegraNegocioException;

import java.util.Optional;

/**
 * Caso de uso: validar as credenciais de um usuário e liberar o acesso ao sistema.
 */
public class AutenticarUsuario {

    private static final String CREDENCIAIS_INVALIDAS = "Matrícula ou senha incorretos.";

    private final UsuarioRepository usuarios;
    private final PasswordHasher hasher;
    private final AuditoriaPort auditoria;

    /**
     * Cria o caso de uso com os repositórios e serviços de que depende.
     *
     * @param usuarios  repositório de usuários
     * @param hasher    conferência de senhas
     * @param auditoria registro das tentativas de acesso
     */
    public AutenticarUsuario(UsuarioRepository usuarios, PasswordHasher hasher, AuditoriaPort auditoria) {
        this.usuarios = usuarios;
        this.hasher = hasher;
        this.auditoria = auditoria;
    }

    /**
     * Autentica o usuário. A mesma mensagem é usada para matrícula inexistente e senha errada,
     * para não revelar quais matrículas existem.
     *
     * @param requisicao credenciais informadas
     * @return dados do usuário autenticado
     * @throws RegraNegocioException se algum campo estiver vazio ou as credenciais forem inválidas
     */
    public UsuarioResponse executar(LoginRequest requisicao) throws RegraNegocioException {
        if (requisicao.matricula() == null || requisicao.matricula().isBlank()) { throw new RegraNegocioException("Matricula invalida."); }
        Validacoes.exigirTexto(requisicao.senha(), "Informe a senha.");

        Optional<Pessoa> encontrado = usuarios.buscarPorMatricula(requisicao.matricula())
                .filter(usuario -> hasher.confere(requisicao.senha(), usuario.getSenhaHash()));

        if (encontrado.isEmpty()) {
            auditoria.registrar(requisicao.matricula(), "LOGIN_FALHA", "Credenciais inválidas");
            throw new RegraNegocioException(CREDENCIAIS_INVALIDAS);
        }

        Pessoa usuario = encontrado.get();
        auditoria.registrar(usuario.getMatricula(), "LOGIN_SUCESSO", usuario.getTipo().name());
        return UsuarioResponse.de(usuario);
    }
}
