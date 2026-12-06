package br.com.devstore.interfaces;

/** Contrato para itens que aceitam cupom de desconto. */
public interface Promocional {

    /**
     * @param percentual valor entre 0 e 100
     * @throws IllegalArgumentException se o percentual estiver fora do intervalo
     */
    void aplicarCupomDesconto(double percentual);
}
