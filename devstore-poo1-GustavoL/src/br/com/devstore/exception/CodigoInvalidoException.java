package br.com.devstore.exception;

/**
 * Exceção checada lançada quando um código de produto é inválido,
 * duplicado ou não é encontrado no estoque.
 */
public class CodigoInvalidoException extends Exception {

    private static final long serialVersionUID = 1L;

    public CodigoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
