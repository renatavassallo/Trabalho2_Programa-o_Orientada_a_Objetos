package br.edu.biblioteca.application.usecases.multa;

import br.edu.biblioteca.application.ports.AuditoriaPort;
import br.edu.biblioteca.application.ports.MultaRepository;
import br.edu.biblioteca.application.ports.TransacaoPort;
import br.edu.biblioteca.application.ports.UsuarioRepository;
import br.edu.biblioteca.application.usecases.usuario.ExigirAdministrador;
import br.edu.biblioteca.domain.exceptions.RegraNegocioException;

import java.math.BigDecimal;

/**
 * Caso de uso responsável pela quitação das multas
 * pendentes de um usuário da biblioteca.
 */
public class QuitarMultasUsuario {

    private final MultaRepository multas;
    private final UsuarioRepository usuarios;
    private final ExigirAdministrador administrador;
    private final AuditoriaPort auditoria;
    private final TransacaoPort transacao;

    /**
     * Cria o caso de uso com suas dependências.
     *
     * @param multas repositório de multas
     * @param usuarios repositório de usuários
     * @param administrador regra de autorização
     * @param auditoria serviço de auditoria
     * @param transacao controle de transações
     */
    public QuitarMultasUsuario(
            MultaRepository multas,
            UsuarioRepository usuarios,
            ExigirAdministrador administrador,
            AuditoriaPort auditoria,
            TransacaoPort transacao) {

        this.multas = multas;
        this.usuarios = usuarios;
        this.administrador = administrador;
        this.auditoria = auditoria;
        this.transacao = transacao;
    }

    /**
     * Registra a quitação das multas pendentes.
     *
     * @param matriculaAdministrador matrícula do administrador
     * @param matriculaUsuario matrícula do usuário
     * @return valor total quitado
     * @throws RegraNegocioException se a operação não for permitida
     */
    public BigDecimal executar(
            String matriculaAdministrador,
            String matriculaUsuario) {

        return transacao.executar(() ->
            executarInterno(
                matriculaAdministrador,
                matriculaUsuario
            )
        );
    }

    private BigDecimal executarInterno(
            String matriculaAdministrador,
            String matriculaUsuario) {

        administrador.verificar(matriculaAdministrador);

        if (matriculaUsuario == null
                || matriculaUsuario.isBlank()) {

            throw new RegraNegocioException(
                "Informe a matrícula do usuário.");
        }

        if (!usuarios.existePorMatricula(matriculaUsuario)) {

            throw new RegraNegocioException(
                "Usuário não encontrado.");
        }

        BigDecimal valorTotal =
            multas.consultarTotalPendente(matriculaUsuario);

        if (valorTotal.signum() <= 0) {

            throw new RegraNegocioException(
                "O usuário não possui multas pendentes.");
        }

        int quantidade =
            multas.quitarPendentes(matriculaUsuario);

        if (quantidade == 0) {

            throw new RegraNegocioException(
                "Nenhuma multa foi quitada.");
        }

        auditoria.registrar(
            matriculaAdministrador,
            "MULTAS_QUITADAS",
            "Usuário: " + matriculaUsuario
                + " | Quantidade: " + quantidade
                + " | Valor: R$ " + valorTotal.toPlainString()
        );

        return valorTotal;
    }
}