package br.edu.biblioteca.adapters.presenters;

/**
 * Resultado de uma operação já traduzido para a interface: sucesso com valor ou falha com mensagem.
 * Evita que as telas precisem tratar exceções do domínio.
 *
 * @param <T>      tipo do valor devolvido em caso de sucesso
 * @param sucesso  {@code true} quando a operação foi concluída
 * @param valor    valor produzido; {@code null} em caso de falha
 * @param mensagem texto pronto para ser exibido ao usuário
 */
public record Resultado<T>(boolean sucesso, T valor, String mensagem) {

    /**
     * Cria um resultado de sucesso.
     *
     * @param valor    valor produzido pela operação
     * @param mensagem mensagem de confirmação
     * @param <T>      tipo do valor
     * @return resultado de sucesso
     */
    public static <T> Resultado<T> ok(T valor, String mensagem) {
        return new Resultado<>(true, valor, mensagem);
    }

    /**
     * Cria um resultado de falha.
     *
     * @param mensagem explicação do problema para o usuário
     * @param <T>      tipo que seria devolvido em caso de sucesso
     * @return resultado de falha
     */
    public static <T> Resultado<T> falha(String mensagem) {
        return new Resultado<>(false, null, mensagem);
    }
}
