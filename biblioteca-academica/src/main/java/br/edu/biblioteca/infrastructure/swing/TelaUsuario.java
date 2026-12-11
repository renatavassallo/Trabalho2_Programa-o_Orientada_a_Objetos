package br.edu.biblioteca.infrastructure.swing;

import br.edu.biblioteca.adapters.presenters.MensagemPresenter;
import br.edu.biblioteca.application.dto.UsuarioResponse;
import br.edu.biblioteca.infrastructure.swing.componentes.JanelaPrincipal;

/**
 * Janela de alunos e professores: catálogo com solicitação de empréstimo e consulta dos próprios empréstimos.
 */
public class TelaUsuario extends JanelaPrincipal {

    /**
     * Monta a janela do usuário com suas seções de navegação.
     *
     * @param usuario             usuário autenticado
     * @param presenter           tradução do perfil para texto
     * @param aoSair              ação executada ao encerrar a sessão
     * @param telaBiblioteca      seção de catálogo
     * @param telaMeusEmprestimos seção de empréstimos do usuário
     */
    public TelaUsuario(UsuarioResponse usuario, MensagemPresenter presenter, Runnable aoSair,
                       TelaBiblioteca telaBiblioteca, TelaMeusEmprestimos telaMeusEmprestimos) {
        super("Área do usuário", usuario, presenter, aoSair);
        adicionarSecao("Catálogo", telaBiblioteca);
        adicionarSecao("Meus empréstimos", telaMeusEmprestimos);
    }
}
