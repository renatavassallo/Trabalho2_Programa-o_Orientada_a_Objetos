package br.edu.biblioteca.application.usecases.livro;

import br.edu.biblioteca.application.dto.CadastroLivroRequest;
import br.edu.biblioteca.application.dto.LivroResponse;
import br.edu.biblioteca.application.ports.AuditoriaPort;
import br.edu.biblioteca.application.ports.LivroRepository;
import br.edu.biblioteca.application.usecases.Validacoes;
import br.edu.biblioteca.application.usecases.usuario.ExigirAdministrador;
import br.edu.biblioteca.domain.entities.Livro;
import br.edu.biblioteca.domain.exceptions.RegraNegocioException;

/**
 * Caso de uso: cadastrar um livro no acervo.
 */
public class CadastrarLivro {

    private final LivroRepository livros;
    private final AuditoriaPort auditoria;
    private final ExigirAdministrador administrador;

    /**
     * Cria o caso de uso com os repositórios e serviços de que depende.
     *
     * @param livros        repositório de livros
     * @param auditoria     registro das operações
     * @param administrador regra de autorização
     */
    public CadastrarLivro(LivroRepository livros, AuditoriaPort auditoria, ExigirAdministrador administrador) {
        this.livros = livros;
        this.auditoria = auditoria;
        this.administrador = administrador;
    }

    /**
     * Valida os dados e grava o livro como disponível.
     *
     * @param requisicao dados do livro
     * @return livro cadastrado
     * @throws RegraNegocioException se quem executa não for administrador, algum dado for inválido
     *                               ou o código já estiver em uso
     */
    public LivroResponse executar(CadastroLivroRequest requisicao) throws RegraNegocioException {
        administrador.verificar(requisicao.matriculaAdministrador());
        Validacoes.exigirPositivo(requisicao.codigo(), "O código do livro deve ser maior que zero.");
        Validacoes.exigirTexto(requisicao.titulo(), "O título do livro não pode estar vazio.");
        Validacoes.exigirTexto(requisicao.autor(), "O autor do livro não pode estar vazio.");
        if (livros.existePorCodigo(requisicao.codigo())) {
            throw new RegraNegocioException("Já existe um livro com esse código.");
        }

        Livro livro = new Livro(requisicao.codigo(), requisicao.titulo().trim(), requisicao.autor().trim());
        livros.salvar(livro);

        auditoria.registrar(requisicao.matriculaAdministrador(), "LIVRO_CADASTRADO",
                "Código " + livro.getCodigo());
        return LivroResponse.de(livro);
    }
}
