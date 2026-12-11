package br.edu.biblioteca.application.usecases.emprestimo;

import br.edu.biblioteca.application.dto.EmprestimoResponse;
import br.edu.biblioteca.application.ports.AuditoriaPort;
import br.edu.biblioteca.application.ports.TransacaoPort;
import br.edu.biblioteca.application.ports.EmprestimoRepository;
import br.edu.biblioteca.application.ports.LivroRepository;
import br.edu.biblioteca.application.ports.MultaRepository;
import br.edu.biblioteca.application.ports.UsuarioRepository;
import br.edu.biblioteca.domain.entities.Emprestimo;
import br.edu.biblioteca.domain.entities.Livro;
import br.edu.biblioteca.domain.entities.Pessoa;
import br.edu.biblioteca.domain.enums.StatusEmprestimo;
import br.edu.biblioteca.domain.exceptions.LimiteEmprestimoException;
import br.edu.biblioteca.domain.exceptions.LivroIndisponivelException;
import br.edu.biblioteca.domain.exceptions.RegraNegocioException;
import br.edu.biblioteca.domain.exceptions.UsuarioBloqueadoException;

import java.util.List;

/**
 * Caso de uso: um usuário solicita o empréstimo de um livro, que aguarda aprovação do administrador.
 */
public class SolicitarEmprestimo {

    private final UsuarioRepository usuarios;
    private final LivroRepository livros;
    private final EmprestimoRepository emprestimos;
    private final MultaRepository multas;
    private final AuditoriaPort auditoria;
    private final TransacaoPort transacao;

    /**
     * Cria o caso de uso com os repositórios e serviços de que depende.
     *
     * @param usuarios    repositório de usuários
     * @param livros      repositório de livros
     * @param emprestimos repositório de empréstimos
     * @param multas      repositório de multas, usado para bloquear quem tem pendências
     * @param auditoria   registro das operações
     */
    public SolicitarEmprestimo(UsuarioRepository usuarios, LivroRepository livros,
                               EmprestimoRepository emprestimos, MultaRepository multas,
                               AuditoriaPort auditoria, TransacaoPort transacao) {
        this.usuarios = usuarios;
        this.livros = livros;
        this.emprestimos = emprestimos;
        this.multas = multas;
        this.auditoria = auditoria;
        this.transacao = transacao;
    }

    /**
     * Registra a solicitação depois de verificar bloqueio por multa, disponibilidade do livro,
     * duplicidade da solicitação e limite de empréstimos do perfil do usuário.
     *
     * @param matriculaUsuario matrícula de quem solicita
     * @param codigoLivro      código do livro desejado
     * @return solicitação registrada, com situação "solicitado"
     * @throws UsuarioBloqueadoException  se o usuário tiver multa pendente
     * @throws LivroIndisponivelException se o livro estiver emprestado
     * @throws LimiteEmprestimoException  se o usuário já atingiu o limite de empréstimos em aberto
     * @throws RegraNegocioException      se usuário ou livro não existirem, ou o livro já tiver sido pedido pelo usuário
     */
    public EmprestimoResponse executar(String matriculaUsuario, int codigoLivro) throws RegraNegocioException {
        return transacao.executar(() -> executarInterno(matriculaUsuario, codigoLivro));
    }

    private EmprestimoResponse executarInterno(String matriculaUsuario, int codigoLivro) {
        Pessoa usuario = usuarios.buscarPorMatricula(matriculaUsuario)
                .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
        Livro livro = livros.buscarPorCodigo(codigoLivro)
                .orElseThrow(() -> new RegraNegocioException("Livro não encontrado."));

        if (multas.existePendentePorUsuario(matriculaUsuario)) {
            throw new UsuarioBloqueadoException(
                    "Há multa pendente em seu nome. Regularize-a para solicitar novos empréstimos.");
        }
        if (!livro.isDisponivel()) {
            throw new LivroIndisponivelException(
                    "O livro \"" + livro.getTitulo() + "\" não está disponível no momento.");
        }

        List<Emprestimo> emAberto = emprestimosEmAberto(matriculaUsuario);
        boolean jaSolicitado = emAberto.stream()
                .anyMatch(emprestimo -> emprestimo.getLivro().getCodigo() == codigoLivro);
        if (jaSolicitado) {
            throw new RegraNegocioException("Você já solicitou ou está com este livro.");
        }
        if (emAberto.size() >= usuario.limiteEmprestimos()) {
            throw new LimiteEmprestimoException(
                    "Limite de " + usuario.limiteEmprestimos() + " empréstimo(s) em aberto atingido.");
        }

        Emprestimo emprestimo = new Emprestimo(usuario, livro);
        emprestimos.salvar(emprestimo);

        auditoria.registrar(matriculaUsuario, "EMPRESTIMO_SOLICITADO", "Livro " + codigoLivro);
        return EmprestimoResponse.de(emprestimo);
    }

    private List<Emprestimo> emprestimosEmAberto(String matriculaUsuario) {
        return emprestimos.listarPorUsuario(matriculaUsuario).stream()
                .filter(emprestimo -> emprestimo.getStatus() == StatusEmprestimo.SOLICITADO
                        || emprestimo.getStatus() == StatusEmprestimo.APROVADO)
                .toList();
    }
}
