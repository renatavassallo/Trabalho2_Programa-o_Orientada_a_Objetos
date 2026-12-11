package br.edu.biblioteca.domain.exceptions;

/** Representa uma violacao especifica de regra de negocio. */
public class UsuarioBloqueadoException extends RegraNegocioException {

    public UsuarioBloqueadoException(String mensagem) {
        super(mensagem);
    }
}
