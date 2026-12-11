package br.edu.biblioteca.domain.exceptions;

/** Representa uma violacao especifica de regra de negocio. */
public class LimiteEmprestimoException extends RegraNegocioException {

    public LimiteEmprestimoException(String mensagem) {
        super(mensagem);
    }
}
