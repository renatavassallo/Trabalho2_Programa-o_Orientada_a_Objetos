package br.edu.biblioteca.adapters.controllers;

import br.edu.biblioteca.adapters.presenters.MensagemPresenter;
import br.edu.biblioteca.adapters.presenters.Resultado;
import br.edu.biblioteca.application.dto.CadastroLivroRequest;
import br.edu.biblioteca.application.dto.FiltroDisponibilidade;
import br.edu.biblioteca.application.dto.LivroResponse;
import br.edu.biblioteca.application.usecases.livro.BuscarLivro;
import br.edu.biblioteca.application.usecases.livro.CadastrarLivro;
import br.edu.biblioteca.application.usecases.livro.ListarLivros;

import java.util.List;

/**
 * Ponte entre as telas de acervo e os casos de uso de livros.
 */
public class LivroController {

    private final CadastrarLivro cadastrarLivro;
    private final ListarLivros listarLivros;
    private final BuscarLivro buscarLivro;
    private final MensagemPresenter presenter;
    private final ConversorDeEntrada conversor;
    private final ExecutorSeguro executor;

    /**
     * Cria o controlador ligado aos casos de uso de que depende.
     *
     * @param cadastrarLivro caso de uso de cadastro
     * @param listarLivros   caso de uso de listagem
     * @param buscarLivro    caso de uso de pesquisa
     * @param presenter      formatação das mensagens
     */
    public LivroController(CadastrarLivro cadastrarLivro, ListarLivros listarLivros,
                           BuscarLivro buscarLivro, MensagemPresenter presenter) {
        this.cadastrarLivro = cadastrarLivro;
        this.listarLivros = listarLivros;
        this.buscarLivro = buscarLivro;
        this.presenter = presenter;
        this.conversor = new ConversorDeEntrada(presenter);
        this.executor = new ExecutorSeguro(presenter);
    }

    /**
     * Cadastra um livro com os textos digitados no formulário.
     *
     * @param matriculaAdministrador matrícula de quem está cadastrando
     * @param codigo                 código digitado
     * @param titulo                 título digitado
     * @param autor                  autor digitado
     * @return livro cadastrado, ou mensagem explicando a falha
     */
    public Resultado<LivroResponse> cadastrar(String matriculaAdministrador, String codigo,
                                              String titulo, String autor) {
        return executor.executar(
                () -> cadastrarLivro.executar(new CadastroLivroRequest(
                        matriculaAdministrador, conversor.inteiro(codigo, "código"), titulo, autor)),
                presenter::livroCadastrado);
    }

    /**
     * Lista todo o acervo.
     *
     * @return todo o acervo
     */
    public Resultado<List<LivroResponse>> listar() {
        return executor.executar(listarLivros::executar, lista -> presenter.resumoDaBusca(lista.size()));
    }

    /**
     * Pesquisa livros por título e situação.
     *
     * @param titulo trecho do título; vazio para não filtrar
     * @param filtro situação desejada
     * @return livros encontrados
     */
    public Resultado<List<LivroResponse>> buscar(String titulo, FiltroDisponibilidade filtro) {
        return executor.executar(() -> buscarLivro.executar(titulo, filtro),
                lista -> presenter.resumoDaBusca(lista.size()));
    }
}
