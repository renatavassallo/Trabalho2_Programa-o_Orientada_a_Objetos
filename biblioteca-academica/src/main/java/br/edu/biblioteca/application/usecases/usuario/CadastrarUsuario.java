package br.edu.biblioteca.application.usecases.usuario;

import br.edu.biblioteca.application.dto.CadastroUsuarioRequest;
import br.edu.biblioteca.application.dto.UsuarioResponse;
import br.edu.biblioteca.application.ports.AuditoriaPort;
import br.edu.biblioteca.application.ports.PasswordHasher;
import br.edu.biblioteca.application.ports.UsuarioRepository;
import br.edu.biblioteca.application.usecases.Validacoes;
import br.edu.biblioteca.domain.entities.Administrador;
import br.edu.biblioteca.domain.entities.Aluno;
import br.edu.biblioteca.domain.entities.Pessoa;
import br.edu.biblioteca.domain.entities.Professor;
import br.edu.biblioteca.domain.enums.TipoUsuario;
import br.edu.biblioteca.domain.exceptions.RegraNegocioException;

/**
 * Caso de uso: cadastrar alunos, professores e administradores.
 */
public class CadastrarUsuario {

    /** Tamanho mínimo aceito para a senha. */
    public static final int TAMANHO_MINIMO_SENHA = 6;

    private final UsuarioRepository usuarios;
    private final PasswordHasher hasher;
    private final AuditoriaPort auditoria;
    private final ExigirAdministrador administrador;

    /**
     * Cria o caso de uso com os repositórios e serviços de que depende.
     *
     * @param usuarios      repositório de usuários
     * @param hasher        geração do hash da senha
     * @param auditoria     registro das operações
     * @param administrador regra de autorização
     */
    public CadastrarUsuario(UsuarioRepository usuarios, PasswordHasher hasher,
                            AuditoriaPort auditoria, ExigirAdministrador administrador) {
        this.usuarios = usuarios;
        this.hasher = hasher;
        this.auditoria = auditoria;
        this.administrador = administrador;
    }

    /**
     * Valida os dados e grava o novo usuário com a senha já protegida por hash.
     *
     * @param requisicao dados do novo usuário
     * @return dados do usuário cadastrado
     * @throws RegraNegocioException se quem executa não for administrador, algum dado for inválido
     *                               ou a matrícula já estiver em uso
     */
    public UsuarioResponse executar(CadastroUsuarioRequest requisicao) throws RegraNegocioException {
        administrador.verificar(requisicao.matriculaAdministrador());
        validar(requisicao);

        Pessoa novo = criar(requisicao.tipo(), requisicao.matricula(),
                requisicao.nome().trim(), hasher.gerarHash(requisicao.senha()));
        usuarios.salvar(novo);

        auditoria.registrar(requisicao.matriculaAdministrador(), "USUARIO_CADASTRADO",
                novo.getTipo() + " " + novo.getMatricula());
        return UsuarioResponse.de(novo);
    }

    private void validar(CadastroUsuarioRequest requisicao) throws RegraNegocioException {
        if (requisicao.tipo() == null) {
            throw new RegraNegocioException("Selecione o tipo de usuário.");
        }
        if (requisicao.matricula() == null || requisicao.matricula().isBlank()) { throw new RegraNegocioException("Matricula invalida."); }
        Validacoes.exigirTexto(requisicao.nome(), "O nome não pode estar vazio.");
        Validacoes.exigirTexto(requisicao.senha(), "A senha não pode estar vazia.");
        if (requisicao.senha().length() < TAMANHO_MINIMO_SENHA) {
            throw new RegraNegocioException(
                    "A senha deve ter pelo menos " + TAMANHO_MINIMO_SENHA + " caracteres.");
        }
        if (usuarios.existePorMatricula(requisicao.matricula())) {
            throw new RegraNegocioException("Já existe um usuário com essa matrícula.");
        }
    }

    private Pessoa criar(TipoUsuario tipo, String matricula, String nome, String senhaHash) {
        return switch (tipo) {
            case ALUNO -> new Aluno(matricula, nome, senhaHash);
            case PROFESSOR -> new Professor(matricula, nome, senhaHash);
            case ADMINISTRADOR -> new Administrador(matricula, nome, senhaHash);
        };
    }
}
