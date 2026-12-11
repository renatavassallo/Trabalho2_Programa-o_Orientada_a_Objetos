package br.edu.biblioteca.adapters.controllers;

import br.edu.biblioteca.adapters.presenters.MensagemPresenter;
import br.edu.biblioteca.domain.exceptions.RegraNegocioException;

/**
 * Converte os textos digitados nos formulários nos tipos esperados pelos casos de uso.
 */
class ConversorDeEntrada {

    private final MensagemPresenter presenter;

    ConversorDeEntrada(MensagemPresenter presenter) {
        this.presenter = presenter;
    }

    /**
     * @param texto texto digitado
     * @param campo nome do campo, usado na mensagem de erro
     * @return número inteiro representado pelo texto
     * @throws RegraNegocioException se o texto não for um número inteiro
     */
    int inteiro(String texto, String campo) throws RegraNegocioException {
        try {
            return Integer.parseInt(texto == null ? "" : texto.trim());
        } catch (NumberFormatException e) {
            throw new RegraNegocioException(presenter.entradaNumericaInvalida(campo));
        }
    }
}
