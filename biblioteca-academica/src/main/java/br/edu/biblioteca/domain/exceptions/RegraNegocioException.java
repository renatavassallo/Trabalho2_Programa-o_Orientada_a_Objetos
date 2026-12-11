package br.edu.biblioteca.domain.exceptions;

/** Indica uma violacao de regra de negocio. */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
