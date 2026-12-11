package br.edu.biblioteca.adapters.controllers;

import br.edu.biblioteca.adapters.presenters.MensagemPresenter;
import br.edu.biblioteca.adapters.presenters.Resultado;
import br.edu.biblioteca.application.usecases.multa.QuitarMultasUsuario;

import java.math.BigDecimal;

/**
 * Intermedeia as operações de multas entre a interface
 * gráfica e os casos de uso.
 */
public class MultaController {

    private final QuitarMultasUsuario quitarMultas;
    private final MensagemPresenter presenter;
    private final ExecutorSeguro executor;

    /**
     * Cria o controlador de multas.
     *
     * @param quitarMultas caso de uso de quitação
     * @param presenter formatador de mensagens
     */
    public MultaController(
            QuitarMultasUsuario quitarMultas,
            MensagemPresenter presenter) {

        this.quitarMultas = quitarMultas;
        this.presenter = presenter;
        this.executor = new ExecutorSeguro(presenter);
    }

    /**
     * Solicita a quitação das multas de um usuário.
     *
     * @param matriculaAdministrador administrador autenticado
     * @param matriculaUsuario matrícula do usuário
     * @return resultado da operação
     */
    public Resultado<BigDecimal> quitar(
            String matriculaAdministrador,
            String matriculaUsuario) {

        return executor.executar(
            () -> quitarMultas.executar(
                matriculaAdministrador,
                matriculaUsuario.trim()
            ),
            valor -> "Pagamento registrado com sucesso. "
                + "Valor quitado: " + presenter.moeda(valor)
        );
    }
}