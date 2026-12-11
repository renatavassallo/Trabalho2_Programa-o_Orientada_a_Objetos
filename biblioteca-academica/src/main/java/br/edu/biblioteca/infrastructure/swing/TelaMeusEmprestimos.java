package br.edu.biblioteca.infrastructure.swing;

import br.edu.biblioteca.adapters.controllers.EmprestimoController;
import br.edu.biblioteca.adapters.presenters.MensagemPresenter;
import br.edu.biblioteca.application.dto.UsuarioResponse;
import br.edu.biblioteca.infrastructure.swing.componentes.Atualizavel;
import br.edu.biblioteca.infrastructure.swing.componentes.BotaoTema;
import br.edu.biblioteca.infrastructure.swing.componentes.Componentes;
import br.edu.biblioteca.infrastructure.swing.componentes.Feedback;
import br.edu.biblioteca.infrastructure.swing.componentes.ModeloTabelaEmprestimos;
import br.edu.biblioteca.infrastructure.swing.componentes.Tarefas;
import br.edu.biblioteca.infrastructure.swing.componentes.Tema;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import java.awt.BorderLayout;

/**
 * Consulta dos empréstimos do próprio usuário: situação, prazo de devolução e atraso.
 */
public class TelaMeusEmprestimos extends JPanel implements Atualizavel {

    private final EmprestimoController controller;
    private final UsuarioResponse usuario;

    private final ModeloTabelaEmprestimos modelo;
    private final JLabel resumo = Componentes.subtitulo(" ");
    private final Feedback feedback = new Feedback();
    private final BotaoTema botaoAtualizar = new BotaoTema("Atualizar", BotaoTema.Estilo.SECUNDARIO);

    /**
     * Monta os componentes da tela e liga os eventos às ações dos controladores.
     *
     * @param controller controlador de empréstimos
     * @param presenter  tradução das situações para texto
     * @param usuario    usuário autenticado, dono dos empréstimos exibidos
     */
    public TelaMeusEmprestimos(EmprestimoController controller, MensagemPresenter presenter,
                               UsuarioResponse usuario) {
        super(new BorderLayout(0, 20));
        this.controller = controller;
        this.usuario = usuario;
        this.modelo = new ModeloTabelaEmprestimos(presenter, false);
        setBackground(Tema.FUNDO);

        add(Componentes.cabecalho("Meus empréstimos",
                "Acompanhe suas solicitações, prazos de devolução e atrasos."), BorderLayout.NORTH);

        JPanel rodape = new JPanel(new BorderLayout(16, 0));
        rodape.setOpaque(false);
        rodape.add(feedback, BorderLayout.CENTER);
        rodape.add(botaoAtualizar, BorderLayout.EAST);

        JPanel base = new JPanel(new BorderLayout(0, 8));
        base.setOpaque(false);
        base.add(resumo, BorderLayout.NORTH);
        base.add(rodape, BorderLayout.CENTER);

        JPanel centro = new JPanel(new BorderLayout(0, 12));
        centro.setOpaque(false);
        JTable tabela = Componentes.tabela(modelo);
        Componentes.definirLarguras(tabela, 50, 380, 130, 110, 90);
        centro.add(Componentes.rolagem(tabela), BorderLayout.CENTER);
        centro.add(base, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        botaoAtualizar.addActionListener(e -> atualizar());
    }

    @Override
    public void atualizar() {
        Tarefas.executar(this, () -> controller.listarDoUsuario(usuario.matricula()), resultado -> {
            if (resultado.sucesso()) {
                modelo.setEmprestimos(resultado.valor());
                resumo.setText(resultado.mensagem());
                feedback.limpar();
            } else {
                feedback.erro(resultado.mensagem());
            }
        }, botaoAtualizar);
    }
}
