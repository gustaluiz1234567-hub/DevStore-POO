package br.com.devstore.service;

import java.util.ArrayList;
import java.util.List;

import br.com.devstore.exception.EstoqueEsgotadoException;
import br.com.devstore.model.Produto;

/** Frente de caixa (PDV): carrinho, baixa de estoque, cupom fiscal e estorno. */
public class CaixaDevStore {

    private static class Item {
        private final Produto produto;
        private int quantidade;
        private final double precoUnitario; // preço congelado no momento da inclusão

        Item(Produto produto, int quantidade) {
            this.produto = produto;
            this.quantidade = quantidade;
            this.precoUnitario = produto.calcularPrecoFinal();
        }

        double subtotal() {
            return precoUnitario * quantidade;
        }
    }

    private final List<Item> carrinho = new ArrayList<>();

    /** Adiciona ao carrinho dando baixa imediata no estoque. */
    public void adicionarItem(Produto p, int qtd) throws EstoqueEsgotadoException {
        p.retirarEstoque(qtd); // lança EstoqueEsgotadoException se faltar
        for (Item it : carrinho) {
            if (it.produto == p && it.precoUnitario == p.calcularPrecoFinal()) {
                it.quantidade += qtd;
                return;
            }
        }
        carrinho.add(new Item(p, qtd));
    }

    public boolean carrinhoVazio() {
        return carrinho.isEmpty();
    }

    public double calcularTotal() {
        double total = 0;
        for (Item it : carrinho) {
            total += it.subtotal();
        }
        return total;
    }

    public void emitirCupomFiscal() {
        System.out.println("\n================ CUPOM FISCAL - DEVSTORE ================");
        for (Item it : carrinho) {
            System.out.printf("%-22s %3d x %-12s = %s%n", it.produto.getNome(), it.quantidade,
                    Produto.moeda(it.precoUnitario), Produto.moeda(it.subtotal()));
            System.out.println("   " + it.produto.gerarNotaFiscal());
        }
        System.out.println("---------------------------------------------------------");
        System.out.println("TOTAL: " + Produto.moeda(calcularTotal()));
        System.out.println("=========================================================");
    }

    /** Fecha a venda: esvazia o carrinho (o estoque já foi baixado). */
    public void finalizarVenda() {
        carrinho.clear();
    }

    /** Cancela a venda devolvendo todos os itens ao estoque (estorno). */
    public void cancelarVenda() {
        for (Item it : carrinho) {
            it.produto.reporEstoque(it.quantidade);
        }
        carrinho.clear();
    }
}
