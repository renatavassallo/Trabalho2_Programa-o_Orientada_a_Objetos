package br.edu.biblioteca.application.ports;

import br.edu.biblioteca.domain.entities.Multa;
import java.math.BigDecimal;

/**
 * Contrato de persistência das multas da biblioteca.
 */
public interface MultaRepository {

    /**
     * Persiste uma multa.
     * @param multa multa a registrar
     */
    void salvar(Multa multa);

    /**
     * Verifica a existência de multas não quitadas.
     * @param matricula matrícula consultada
     * @return true se houver multa pendente
     */
    boolean existePendentePorUsuario(String matricula);

    /**
     * Consulta o valor total das multas pendentes.
     *
     * @param matricula matrícula do usuário
     * @return valor total pendente
     */
    BigDecimal consultarTotalPendente(String matricula);

    /**
     * Registra a quitação das multas pendentes.
     *
     * @param matricula matrícula do usuário
     * @return quantidade de multas quitadas
     */
    int quitarPendentes(String matricula);
}