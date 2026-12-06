package br.com.devstore.service;

import br.com.devstore.model.Produto;

/** Mapa físico do galpão: matriz bidimensional [corredor][prateleira]. */
public class GalpaoEstoque {

    private final Produto[][] posicoes;

    public GalpaoEstoque(int corredores, int prateleiras) {
        if (corredores <= 0 || prateleiras <= 0) {
            throw new IllegalArgumentException("Dimensões do galpão devem ser positivas.");
        }
        this.posicoes = new Produto[corredores][prateleiras];
    }

    public int getCorredores() {
        return posicoes.length;
    }

    public int getPrateleiras() {
        return posicoes[0].length;
    }

    public boolean posicaoValida(int corredor, int prateleira) {
        return corredor >= 0 && corredor < getCorredores()
                && prateleira >= 0 && prateleira < getPrateleiras();
    }

    public boolean estaOcupada(int corredor, int prateleira) {
        return posicaoValida(corredor, prateleira) && posicoes[corredor][prateleira] != null;
    }

    /** @return true se alocou; false se a posição é inválida, ocupada ou o produto é nulo */
    public boolean alocarProduto(Produto p, int corredor, int prateleira) {
        if (p == null || !posicaoValida(corredor, prateleira) || estaOcupada(corredor, prateleira)) {
            return false;
        }
        posicoes[corredor][prateleira] = p;
        return true;
    }

    /** Libera a posição (a referência é zerada para o GC recolher o objeto, se não houver outras). */
    public Produto removerProduto(int corredor, int prateleira) {
        if (!estaOcupada(corredor, prateleira)) {
            return null;
        }
        Produto removido = posicoes[corredor][prateleira];
        posicoes[corredor][prateleira] = null;
        return removido;
    }

    public double calcularTaxaOcupacao() {
        int ocupadas = 0;
        for (Produto[] corredor : posicoes) {
            for (Produto p : corredor) {
                if (p != null) {
                    ocupadas++;
                }
            }
        }
        return 100.0 * ocupadas / (getCorredores() * getPrateleiras());
    }

    public void exibirMapaGalpao() {
        System.out.println("\n=== MAPA DO GALPÃO ===");
        System.out.print("           ");
        for (int j = 0; j < getPrateleiras(); j++) {
            System.out.printf("  Prat.%-3d ", j);
        }
        System.out.println();
        for (int i = 0; i < getCorredores(); i++) {
            System.out.printf("Corredor %-2d ", i);
            for (int j = 0; j < getPrateleiras(); j++) {
                System.out.printf("%-11s", posicoes[i][j] == null ? "[LIVRE]" : "[OCUPADO]");
            }
            System.out.println();
        }
        System.out.println("\nProdutos alocados:");
        boolean algum = false;
        for (int i = 0; i < getCorredores(); i++) {
            for (int j = 0; j < getPrateleiras(); j++) {
                if (posicoes[i][j] != null) {
                    algum = true;
                    System.out.printf("  Corredor %d / Prateleira %d -> [%d] %s%n",
                            i, j, posicoes[i][j].getCodigo(), posicoes[i][j].getNome());
                }
            }
        }
        if (!algum) {
            System.out.println("  (nenhum)");
        }
        System.out.printf("Taxa de ocupação: %.1f%%%n", calcularTaxaOcupacao());
    }
}
