package br.edu.biblioteca.application.ports;

/** Contrato para registro de eventos de auditoria. */
public interface AuditoriaPort {

    /**
     * Registra um evento de auditoria.
     * @param matriculaAutor matrícula do autor da ação
     * @param acao tipo do evento
     * @param detalhe descrição do evento
     */
    void registrar(String matriculaAutor,
                   String acao,
                   String detalhe);
}
