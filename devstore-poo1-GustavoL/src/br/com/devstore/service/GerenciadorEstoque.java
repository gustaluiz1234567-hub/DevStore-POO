package br.com.devstore.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.com.devstore.exception.CodigoInvalidoException;
import br.com.devstore.model.Produto;

/** Gerencia o catálogo de produtos usando uma coleção dinâmica (ArrayList). */
public class GerenciadorEstoque {

    private final ArrayList<Produto> produtos = new ArrayList<>();

    // ---------- CRUD ----------

    public void cadastrarProduto(Produto p) throws CodigoInvalidoException {
        if (p == null) {
            throw new CodigoInvalidoException("Produto inválido (nulo).");
        }
        if (existe(p.getCodigo())) {
            throw new CodigoInvalidoException("Já existe um produto com o código " + p.getCodigo() + ".");
        }
        produtos.add(p);
    }

    private boolean existe(int codigo) {
        for (Produto p : produtos) {
            if (p.getCodigo() == codigo) {
                return true;
            }
        }
        return false;
    }

    /** Busca linear por código. */
    public Produto buscarProdutoPorCodigo(int codigo) throws CodigoInvalidoException {
        if (codigo <= 0) {
            throw new CodigoInvalidoException("Código deve ser maior que zero.");
        }
        for (Produto p : produtos) {
            if (p.getCodigo() == codigo) {
                return p;
            }
        }
        throw new CodigoInvalidoException("Produto com código " + codigo + " não encontrado.");
    }

    /** Busca textual (contém, sem diferenciar maiúsculas de minúsculas). */
    public List<Produto> buscarProdutosPorNome(String trecho) {
        List<Produto> resultado = new ArrayList<>();
        if (trecho == null) {
            return resultado;
        }
        String chave = trecho.trim().toLowerCase();
        for (Produto p : produtos) {
            if (p.getNome().toLowerCase().contains(chave)) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    public Produto removerProdutoPorCodigo(int codigo) throws CodigoInvalidoException {
        Produto p = buscarProdutoPorCodigo(codigo);
        produtos.remove(p);
        return p;
    }

    public int getQuantidadeProdutos() {
        return produtos.size();
    }

    public List<Produto> getProdutos() {
        return Collections.unmodifiableList(produtos);
    }

    /** Substitui o catálogo (usado na carga a partir de arquivo), ignorando códigos repetidos. */
    public void substituirCatalogo(List<Produto> novos) {
        produtos.clear();
        for (Produto p : novos) {
            if (!existe(p.getCodigo())) {
                produtos.add(p);
            }
        }
    }

    // ---------- Ordenação ----------

    /**
     * Bubble Sort crescente pelo preço final de venda.
     * @return tempo gasto em nanossegundos
     */
    public long ordenarEstoquePorPreco() {
        long inicio = System.nanoTime();
        int n = produtos.size();
        boolean trocou = true;
        for (int i = 0; i < n - 1 && trocou; i++) {
            trocou = false;
            for (int j = 0; j < n - 1 - i; j++) {
                if (produtos.get(j).calcularPrecoFinal() > produtos.get(j + 1).calcularPrecoFinal()) {
                    Collections.swap(produtos, j, j + 1);
                    trocou = true;
                }
            }
        }
        return System.nanoTime() - inicio;
    }

    /**
     * Selection Sort alfabético pelo nome.
     * @return tempo gasto em nanossegundos
     */
    public long ordenarEstoquePorNome() {
        long inicio = System.nanoTime();
        int n = produtos.size();
        for (int i = 0; i < n - 1; i++) {
            int menor = i;
            for (int j = i + 1; j < n; j++) {
                if (produtos.get(j).getNome().compareToIgnoreCase(produtos.get(menor).getNome()) < 0) {
                    menor = j;
                }
            }
            if (menor != i) {
                Collections.swap(produtos, i, menor);
            }
        }
        return System.nanoTime() - inicio;
    }

    // ---------- Exibição ----------

    public void exibirEstoque(String titulo) {
        System.out.println("\n=== " + titulo + " (" + produtos.size() + " produtos) ===");
        if (produtos.isEmpty()) {
            System.out.println("(estoque vazio)");
            return;
        }
        for (Produto p : produtos) {
            System.out.println(p);
        }
    }
}
