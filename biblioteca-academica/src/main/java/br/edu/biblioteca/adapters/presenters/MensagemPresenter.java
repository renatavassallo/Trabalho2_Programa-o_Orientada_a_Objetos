package br.edu.biblioteca.adapters.presenters;

import br.edu.biblioteca.application.dto.DevolucaoResponse;
import br.edu.biblioteca.application.dto.EmprestimoResponse;
import br.edu.biblioteca.application.dto.FiltroDisponibilidade;
import br.edu.biblioteca.application.dto.LivroResponse;
import br.edu.biblioteca.application.dto.UsuarioResponse;
import br.edu.biblioteca.domain.enums.StatusEmprestimo;
import br.edu.biblioteca.domain.enums.TipoUsuario;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Transforma dados e eventos do sistema em textos legíveis para o usuário.
 * Concentra o vocabulário da interface em um único lugar.
 */
public class MensagemPresenter {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    /**
     * Cria o presenter. Não guarda estado, então uma única instância pode ser compartilhada.
     */
    public MensagemPresenter() {
        // sem dependências
    }

    /**
     * Traduz a situação de um empréstimo para texto.
     *
     * @param status situação do empréstimo
     * @return nome da situação em português
     */
    public String rotulo(StatusEmprestimo status) {
        return switch (status) {
            case SOLICITADO -> "Solicitado";
            case APROVADO -> "Em andamento";
            case NEGADO -> "Negado";
            case DEVOLVIDO -> "Devolvido";
        };
    }

    /**
     * Traduz o perfil de um usuário para texto.
     *
     * @param tipo perfil do usuário
     * @return nome do perfil em português
     */
    public String rotulo(TipoUsuario tipo) {
        return switch (tipo) {
            case ALUNO -> "Aluno";
            case PROFESSOR -> "Professor";
            case ADMINISTRADOR -> "Administrador";
        };
    }

    /**
     * Traduz o filtro de situação dos livros para texto.
     *
     * @param filtro filtro de situação do livro
     * @return nome do filtro em português
     */
    public String rotulo(FiltroDisponibilidade filtro) {
        return switch (filtro) {
            case TODOS -> "Todos";
            case DISPONIVEIS -> "Disponíveis";
            case EMPRESTADOS -> "Emprestados";
        };
    }

    /**
     * Formata um valor monetário no padrão brasileiro.
     *
     * @param valor valor monetário
     * @return valor formatado como moeda brasileira
     */
    public String moeda(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(PT_BR).format(valor);
    }

    /**
     * Monta o aviso de que um campo numérico recebeu um texto inválido.
     *
     * @param campo nome do campo numérico
     * @return aviso de que o campo precisa conter um número inteiro
     */
    public String entradaNumericaInvalida(String campo) {
        return "O campo " + campo + " deve conter apenas números.";
    }

    /**
     * Fornece a mensagem genérica usada para falhas imprevistas.
     *
     * @return mensagem genérica para falhas imprevistas, sem detalhes técnicos
     */
    public String erroInesperado() {
        return "Não foi possível concluir a operação. Tente novamente; se persistir, avise o suporte.";
    }

    /**
     * Resume o resultado de uma consulta.
     *
     * @param quantidade total de itens encontrados
     * @return resumo de uma consulta
     */
    public String resumoDaBusca(int quantidade) {
        return quantidade == 0 ? "Nenhum resultado encontrado." : quantidade + " resultado(s) encontrado(s).";
    }

    /**
     * Monta a saudação exibida ao usuário que acabou de entrar.
     *
     * @param usuario usuário autenticado
     * @return saudação de boas-vindas
     */
    public String boasVindas(UsuarioResponse usuario) {
        return "Bem-vindo(a), " + usuario.nome() + ".";
    }

    /**
     * Monta a confirmação de cadastro de um usuário.
     *
     * @param usuario usuário cadastrado
     * @return confirmação do cadastro
     */
    public String usuarioCadastrado(UsuarioResponse usuario) {
        return rotulo(usuario.tipo()) + " \"" + usuario.nome() + "\" cadastrado(a) com sucesso.";
    }

    /**
     * Monta a confirmação de cadastro de um livro.
     *
     * @param livro livro cadastrado
     * @return confirmação do cadastro
     */
    public String livroCadastrado(LivroResponse livro) {
        return "Livro \"" + livro.titulo() + "\" cadastrado com sucesso.";
    }

    /**
     * Monta a confirmação do envio de uma solicitação de empréstimo.
     *
     * @param emprestimo solicitação registrada
     * @return confirmação da solicitação
     */
    public String emprestimoSolicitado(EmprestimoResponse emprestimo) {
        return "Solicitação de \"" + emprestimo.tituloLivro() + "\" enviada. Aguarde a aprovação.";
    }

    /**
     * Monta a confirmação da aprovação de um empréstimo.
     *
     * @param emprestimo empréstimo aprovado
     * @return confirmação da aprovação, com o prazo de devolução
     */
    public String emprestimoAprovado(EmprestimoResponse emprestimo) {
        return "Empréstimo aprovado. Devolução prevista para " + emprestimo.dataPrevistaDevolucao() + ".";
    }

    /**
     * Monta a confirmação de que uma solicitação foi negada.
     *
     * @return confirmação de que a solicitação foi negada
     */
    public String emprestimoNegado() {
        return "Solicitação negada.";
    }

    /**
     * Monta a confirmação de uma devolução, informando atraso e multa quando houver.
     *
     * @param devolucao resultado da devolução
     * @return confirmação, informando atraso e multa quando existirem
     */
    public String devolucaoRegistrada(DevolucaoResponse devolucao) {
        if (!devolucao.houveMulta()) {
            return "Devolução registrada. Livro disponível novamente.";
        }
        return "Devolução registrada com " + devolucao.diasDeAtraso() + " dia(s) de atraso. Multa gerada: "
                + moeda(devolucao.valorMulta()) + ".";
    }
}