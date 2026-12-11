package br.edu.biblioteca.adapters.controllers;

import br.edu.biblioteca.adapters.presenters.MensagemPresenter;
import br.edu.biblioteca.adapters.presenters.Resultado;
import br.edu.biblioteca.application.dto.LoginRequest;
import br.edu.biblioteca.application.dto.UsuarioResponse;
import br.edu.biblioteca.application.usecases.usuario.AutenticarUsuario;

/**
 * Ponte entre a tela de login e o caso de uso de autenticação.
 */
public class LoginController {

    private final AutenticarUsuario autenticarUsuario;
    private final MensagemPresenter presenter;
    private final ConversorDeEntrada conversor;
    private final ExecutorSeguro executor;

    /**
     * Cria o controlador ligado aos casos de uso de que depende.
     *
     * @param autenticarUsuario caso de uso de autenticação
     * @param presenter         formatação das mensagens
     */
    public LoginController(AutenticarUsuario autenticarUsuario, MensagemPresenter presenter) {
        this.autenticarUsuario = autenticarUsuario;
        this.presenter = presenter;
        this.conversor = new ConversorDeEntrada(presenter);
        this.executor = new ExecutorSeguro(presenter);
    }

    /**
     * Tenta autenticar com os textos digitados na tela.
     *
     * @param matricula matrícula digitada
     * @param senha     senha digitada
     * @return usuário autenticado, ou mensagem explicando a falha
     */
    public Resultado<UsuarioResponse> autenticar(String matricula, String senha) {
        return executor.executar(
                () -> autenticarUsuario.executar(
                        new LoginRequest(matricula.trim(), senha)),
                presenter::boasVindas);
    }
}
