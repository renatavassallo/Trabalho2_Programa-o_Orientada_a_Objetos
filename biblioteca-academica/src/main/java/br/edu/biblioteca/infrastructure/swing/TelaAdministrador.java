package br.edu.biblioteca.infrastructure.swing;

import br.edu.biblioteca.adapters.presenters.MensagemPresenter;
import br.edu.biblioteca.application.dto.UsuarioResponse;
import br.edu.biblioteca.infrastructure.swing.componentes.JanelaPrincipal;

/**
 * Janela administrativa para gestão do acervo,
 * usuários, empréstimos e multas.
 */
public class TelaAdministrador extends JanelaPrincipal {

    /**
     * Monta a janela administrativa e suas seções.
     *
     * @param usuario administrador autenticado
     * @param presenter formatador de mensagens
     * @param aoSair ação de encerramento da sessão
     * @param telaLivros seção de livros
     * @param telaCadastroUsuario seção de cadastro
     * @param telaEmprestimos seção de empréstimos
     * @param telaMultas seção de multas
     */
    public TelaAdministrador(
            UsuarioResponse usuario,
            MensagemPresenter presenter,
            Runnable aoSair,
            TelaLivros telaLivros,
            TelaCadastroUsuario telaCadastroUsuario,
            TelaGestaoEmprestimos telaEmprestimos,
            TelaMultas telaMultas) {

        super("Área do administrador", usuario, presenter, aoSair);

        adicionarSecao("Empréstimos", telaEmprestimos);
        adicionarSecao("Livros", telaLivros);
        adicionarSecao("Cadastrar usuário", telaCadastroUsuario);
        adicionarSecao("Multas", telaMultas);
    }
}