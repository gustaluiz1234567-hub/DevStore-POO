package br.com.devstore.exception;

/**
 * Exceção checada lançada quando se tenta retirar do estoque
 * uma quantidade maior do que a disponível.
 */
public class EstoqueEsgotadoException extends Exception {

    private static final long serialVersionUID = 1L;

    public EstoqueEsgotadoException(String mensagem) {
        super(mensagem);
    }
}
