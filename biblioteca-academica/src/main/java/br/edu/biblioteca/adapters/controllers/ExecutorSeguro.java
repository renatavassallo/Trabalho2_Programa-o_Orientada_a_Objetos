package br.edu.biblioteca.adapters.controllers;

import br.edu.biblioteca.adapters.presenters.MensagemPresenter;
import br.edu.biblioteca.adapters.presenters.Resultado;
import br.edu.biblioteca.domain.exceptions.RegraNegocioException;

import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Executa um caso de uso e converte qualquer desfecho em {@link Resultado}.
 * Erros de regra de negócio viram mensagens claras; falhas imprevistas são registradas em log
 * (preservando a causa) e mostradas ao usuário de forma genérica.
 */
class ExecutorSeguro {

    private static final Logger LOG = Logger.getLogger(ExecutorSeguro.class.getName());

    /**
     * Operação que pode falhar por regra de negócio.
     *
     * @param <T> tipo produzido
     */
    @FunctionalInterface
    interface Operacao<T> {
        T executar() throws RegraNegocioException;
    }

    private final MensagemPresenter presenter;

    ExecutorSeguro(MensagemPresenter presenter) {
        this.presenter = presenter;
    }

    /**
     * @param operacao        trabalho a executar
     * @param mensagemSucesso função que monta a mensagem de confirmação a partir do valor produzido
     * @param <T>             tipo produzido
     * @return sucesso com o valor, ou falha com a mensagem adequada
     */
    <T> Resultado<T> executar(Operacao<T> operacao, Function<T, String> mensagemSucesso) {
        try {
            T valor = operacao.executar();
            return Resultado.ok(valor, mensagemSucesso.apply(valor));
        } catch (RegraNegocioException e) {
            return Resultado.falha(e.getMessage());
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Falha inesperada ao executar caso de uso", e);
            return Resultado.falha(presenter.erroInesperado());
        }
    }
}
