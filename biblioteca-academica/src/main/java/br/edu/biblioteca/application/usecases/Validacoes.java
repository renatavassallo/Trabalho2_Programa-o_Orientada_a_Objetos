package br.edu.biblioteca.application.usecases;

import br.edu.biblioteca.domain.exceptions.RegraNegocioException;

/**
 * Validações simples de entrada compartilhadas pelos casos de uso.
 */
public final class Validacoes {

    private Validacoes() {
    }

    /**
     * Exige que o texto tenha conteúdo além de espaços em branco.
     *
     * @param texto    valor a validar
     * @param mensagem mensagem da exceção em caso de falha
     * @throws RegraNegocioException se o texto for nulo ou vazio
     */
    public static void exigirTexto(String texto, String mensagem) throws RegraNegocioException {
        if (texto == null || texto.isBlank()) {
            throw new RegraNegocioException(mensagem);
        }
    }

    /**
     * Exige que o número seja maior que zero.
     *
     * @param numero   valor a validar
     * @param mensagem mensagem da exceção em caso de falha
     * @throws RegraNegocioException se o número for menor ou igual a zero
     */
    public static void exigirPositivo(int numero, String mensagem) throws RegraNegocioException {
        if (numero <= 0) {
            throw new RegraNegocioException(mensagem);
        }
    }
}
