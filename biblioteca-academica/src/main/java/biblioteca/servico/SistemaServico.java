
package biblioteca.servico;

import biblioteca.domain.excecao.*;
import biblioteca.domain.modelo.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Serviço principal do sistema de biblioteca.
 *
 * Gerencia usuários, autenticação, sessões, livros,
 * solicitações de empréstimo, devoluções e multas.
 *
 * As senhas são verificadas com BCrypt.
 * Operações administrativas exigem uma sessão autorizada.
 */
public class SistemaServico {

    private final Map<String, Pessoa> usuariosCadastrados = new HashMap<>();
    private final List<Livro> acervoLivros = new ArrayList<>();
    private final List<SolicitacaoEmprestimo> solicitacoes = new ArrayList<>();

    private static SistemaServico instancia;

    /** Usuário autenticado na sessão atual. */
    private Pessoa usuarioLogado;

    /**
     * Inicializa os livros e, quando configurado,
     * o administrador inicial.
     */
    private SistemaServico() {

        String matriculaAdmin =
                System.getenv("BIBLIOTECA_ADMIN_MATRICULA");

        String senhaAdmin =
                System.getenv("BIBLIOTECA_ADMIN_SENHA");

        if (matriculaAdmin != null
                && !matriculaAdmin.isBlank()
                && senhaAdmin != null
                && !senhaAdmin.isBlank()
                && !("admin".equals(matriculaAdmin)
                     && "admin123".equals(senhaAdmin))) {

            Administrador admin = new Administrador(
                    matriculaAdmin,
                    "Administrador",
                    senhaAdmin
            );

            usuariosCadastrados.put(
                    admin.getMatricula(), admin
            );
        }

        acervoLivros.add(
                new Livro(101, "Java como Programar", "Deitel")
        );

        acervoLivros.add(
                new Livro(102, "Engenharia de Software", "Sommerville")
        );
    }

    /**
     * Retorna a instância única do serviço.
     *
     * @return instância do serviço
     */
    public static SistemaServico getInstancia() {
        if (instancia == null) {
            instancia = new SistemaServico();
        }
        return instancia;
    }

    /**
     * Cadastra um usuário comum.
     * O cadastro público de administradores é bloqueado.
     *
     * @param p usuário a cadastrar
     * @return true se cadastrado; false caso contrário
     */
    public boolean cadastrarUsuario(Pessoa p) {

        if (p == null || p instanceof Administrador) {
            return false;
        }

        if (usuariosCadastrados.containsKey(p.getMatricula())) {
            return false;
        }

        usuariosCadastrados.put(p.getMatricula(), p);
        return true;
    }

    /**
     * Verifica as credenciais com BCrypt.
     * Este método não inicia uma sessão.
     *
     * @param matricula matrícula informada
     * @param senhaDigitada senha informada
     * @return usuário autenticado ou null
     */
    public Pessoa realizarLogin(
            String matricula,
            String senhaDigitada
    ) {

        if (matricula == null || senhaDigitada == null) {
            return null;
        }

        Pessoa usuario = usuariosCadastrados.get(matricula);

        if (usuario != null
                && usuario.verificarSenha(senhaDigitada)) {
            return usuario;
        }

        return null;
    }

    /**
     * Inicia uma sessão após verificar as credenciais
     * e o perfil solicitado.
     *
     * @param matricula matrícula informada
     * @param senha senha informada
     * @param acessoAdmin true para acesso administrativo
     * @return usuário autenticado ou null
     */
    public Pessoa iniciarSessao(
            String matricula,
            String senha,
            boolean acessoAdmin
    ) {

        usuarioLogado = null;

        Pessoa usuario = realizarLogin(matricula, senha);

        if (usuario == null) {
            return null;
        }

        if (acessoAdmin && !(usuario instanceof Administrador)) {
            return null;
        }

        if (!acessoAdmin && !(usuario instanceof Aluno)) {
            return null;
        }

        usuarioLogado = usuario;
        return usuario;
    }

    /**
     * Encerra a sessão atual.
     */
    public void encerrarSessao() {
        usuarioLogado = null;
    }

    /**
     * Exige um administrador autenticado.
     *
     * @throws SecurityException se não houver autorização
     */
    private void exigirAdministrador() {

        if (!(usuarioLogado instanceof Administrador)) {
            throw new SecurityException(
                    "Acesso negado: operação exclusiva de administrador."
            );
        }
    }

    /**
     * Busca um livro por código ou parte do título.
     *
     * @param termo código ou título
     * @return livro encontrado ou null
     */
    public Livro buscarLivroDinamico(String termo) {

        if (termo == null || termo.isBlank()) {
            return null;
        }

        try {
            int codigo = Integer.parseInt(termo.trim());

            for (Livro l : acervoLivros) {
                if (l.getCodigo() == codigo) {
                    return l;
                }
            }
        } catch (NumberFormatException e) {
            // Pesquisa pelo título.
        }

        for (Livro l : acervoLivros) {
            if (l.getTitulo().toLowerCase()
                    .contains(termo.toLowerCase().trim())) {
                return l;
            }
        }

        return null;
    }

    /**
     * Registra uma solicitação de empréstimo.
     *
     * @param termoBusca código ou título
     * @param usuario usuário solicitante
     * @throws ValidacaoException se o livro não estiver disponível
     */
    public void solicitarEmprestimo(
            String termoBusca,
            Pessoa usuario
    ) throws ValidacaoException {

        Livro livro = buscarLivroDinamico(termoBusca);

        if (livro == null) {
            throw new ValidacaoException(
                    "Livro não encontrado pelo Código ou Título informado."
            );
        }

        if (!livro.isDisponivel()) {
            throw new ValidacaoException(
                    "Livro já está emprestado."
            );
        }

        solicitacoes.add(
                new SolicitacaoEmprestimo(livro, usuario)
        );
    }

    /**
     * Lista os livros emprestados ao usuário.
     *
     * @param matricula matrícula do usuário
     * @return livros com empréstimos aprovados
     */
    public List<Livro> getLivrosEmprestadosPorUsuario(
            String matricula
    ) {

        List<Livro> livrosAlugados = new ArrayList<>();

        for (SolicitacaoEmprestimo s : solicitacoes) {
            if (s.getUsuario().getMatricula().equals(matricula)
                    && s.getStatus().equals("APROVADO")) {
                livrosAlugados.add(s.getLivro());
            }
        }

        return livrosAlugados;
    }

    /**
     * Cadastra um livro.
     *
     * @param livro livro a cadastrar
     * @throws ValidacaoException erro de validação
     * @throws SecurityException se não houver administrador autenticado
     */
    public void cadastrarLivro(Livro livro)
            throws ValidacaoException {

        exigirAdministrador();
        acervoLivros.add(livro);
    }

    /**
     * Lista solicitações pendentes.
     *
     * @return solicitações pendentes
     */
    public List<SolicitacaoEmprestimo> getSolicitacoesPendentes() {

        List<SolicitacaoEmprestimo> pendentes = new ArrayList<>();

        for (SolicitacaoEmprestimo s : solicitacoes) {
            if (s.getStatus().equals("PENDENTE")) {
                pendentes.add(s);
            }
        }

        return pendentes;
    }

    /**
     * Aprova uma solicitação.
     *
     * @param s solicitação
     * @throws SecurityException se não houver autorização
     */
    public void aprovarSolicitacao(SolicitacaoEmprestimo s) {

        exigirAdministrador();
        s.setStatus("APROVADO");
        s.getLivro().emprestar();
    }

    /**
     * Nega uma solicitação.
     *
     * @param s solicitação
     * @throws SecurityException se não houver autorização
     */
    public void negarSolicitacao(SolicitacaoEmprestimo s) {

        exigirAdministrador();
        s.setStatus("NEGADO");
    }

    /**
     * Lista o acervo ordenado por título.
     *
     * @return lista ordenada de livros
     */
    public List<Livro> listarAcervoOrdenado() {

        List<Livro> listaOrdenada = new ArrayList<>(acervoLivros);

        Collections.sort(
                listaOrdenada,
                new Comparator<Livro>() {
                    @Override
                    public int compare(
                            Livro livro1,
                            Livro livro2
                    ) {
                        return livro1.getTitulo()
                                .compareToIgnoreCase(
                                        livro2.getTitulo()
                                );
                    }
                }
        );

        return listaOrdenada;
    }

    /**
     * Lista empréstimos ativos.
     *
     * @return empréstimos aprovados
     */
    public List<SolicitacaoEmprestimo> getEmprestimosAtivos() {

        List<SolicitacaoEmprestimo> ativos = new ArrayList<>();

        for (SolicitacaoEmprestimo s : solicitacoes) {
            if (s.getStatus().equals("APROVADO")) {
                ativos.add(s);
            }
        }

        return ativos;
    }

    /**
     * Registra uma devolução e calcula a multa.
     *
     * @param emprestimo empréstimo a finalizar
     * @param diasAtraso dias de atraso
     * @return valor da multa
     * @throws SecurityException se não houver autorização
     */
    public double realizarDevolucao(
            SolicitacaoEmprestimo emprestimo,
            int diasAtraso
    ) {

        exigirAdministrador();

        double multa = CalculadoraMulta.calcular(
                emprestimo.getUsuario(),
                diasAtraso
        );

        if (multa > 0) {
            emprestimo.getUsuario().adicionarMulta(multa);
        }

        emprestimo.setStatus("DEVOLVIDO");
        emprestimo.getLivro().devolver();

        return multa;
    }
}
