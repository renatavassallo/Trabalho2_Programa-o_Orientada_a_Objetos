package br.edu.biblioteca.domain.exceptions;

/** Representa uma violacao especifica de regra de negocio. */
public class LivroIndisponivelException extends RegraNegocioException {

    public LivroIndisponivelException(String mensagem) {
        super(mensagem);
    }
}
