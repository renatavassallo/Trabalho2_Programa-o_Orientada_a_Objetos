package br.edu.biblioteca.application.ports;

import java.util.function.Supplier;

/** Define a execucao atomica de uma operacao. */
public interface TransacaoPort {

    /**
     * Executa uma operação em um contexto transacional.
     * @param <T> tipo do resultado
     * @param operacao operação a executar
     * @return resultado da operação
     */
    <T> T executar(Supplier<T> operacao);
}
