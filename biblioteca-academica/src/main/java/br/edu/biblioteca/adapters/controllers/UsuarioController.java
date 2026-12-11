package br.edu.biblioteca.adapters.controllers;

import br.edu.biblioteca.adapters.presenters.MensagemPresenter;
import br.edu.biblioteca.adapters.presenters.Resultado;
import br.edu.biblioteca.application.dto.CadastroUsuarioRequest;
import br.edu.biblioteca.application.dto.UsuarioResponse;
import br.edu.biblioteca.application.usecases.usuario.CadastrarUsuario;
import br.edu.biblioteca.domain.enums.TipoUsuario;

/**
 * Ponte entre as telas de gestão de usuários e os respectivos casos de uso.
 */
public class UsuarioController {

    private final CadastrarUsuario cadastrarUsuario;
    private final MensagemPresenter presenter;
    private final ConversorDeEntrada conversor;
    private final ExecutorSeguro executor;

    /**
     * Cria o controlador ligado aos casos de uso de que depende.
     *
     * @param cadastrarUsuario caso de uso de cadastro
     * @param presenter        formatação das mensagens
     */
    public UsuarioController(CadastrarUsuario cadastrarUsuario, MensagemPresenter presenter) {
        this.cadastrarUsuario = cadastrarUsuario;
        this.presenter = presenter;
        this.conversor = new ConversorDeEntrada(presenter);
        this.executor = new ExecutorSeguro(presenter);
    }

    /**
     * Cadastra um usuário com os textos digitados no formulário.
     *
     * @param matriculaAdministrador matrícula de quem está cadastrando
     * @param tipo                   perfil escolhido
     * @param matricula              matrícula digitada
     * @param nome                   nome digitado
     * @param senha                  senha digitada
     * @return usuário cadastrado, ou mensagem explicando a falha
     */
    public Resultado<UsuarioResponse> cadastrar(String matriculaAdministrador, TipoUsuario tipo,
                                                String matricula, String nome, String senha) {
        return executor.executar(
                () -> cadastrarUsuario.executar(new CadastroUsuarioRequest(
                        matriculaAdministrador, tipo, matricula.trim(), nome, senha)),
                presenter::usuarioCadastrado);
    }
}
