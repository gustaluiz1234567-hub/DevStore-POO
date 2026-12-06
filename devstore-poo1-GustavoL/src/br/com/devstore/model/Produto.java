package br.com.devstore.model;

import java.util.Locale;

import br.com.devstore.exception.EstoqueEsgotadoException;
import br.com.devstore.interfaces.Vendavel;

/**
 * Superclasse abstrata de todos os produtos da DevStore.
 * Não pode ser instanciada diretamente: é preciso uma categoria concreta.
 */
public abstract class Produto implements Vendavel {

    private int codigo;
    private String nome;
    private double precoBase;
    private int quantidade;

    protected Produto(int codigo, String nome, double precoBase, int quantidade) {
        setCodigo(codigo);
        setNome(nome);
        setPrecoBase(precoBase);
        setQuantidade(quantidade);
    }

    // ---------- Regra de negócio polimórfica ----------

    /** Preço de venda final, calculado de forma específica por cada categoria. */
    public abstract double calcularPrecoFinal();

    /** Identificador da categoria (usado na persistência). */
    public abstract String getCategoria();

    // ---------- Operações de estoque ----------

    public void retirarEstoque(int qtd) throws EstoqueEsgotadoException {
        if (qtd <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser positiva.");
        }
        if (qtd > quantidade) {
            throw new EstoqueEsgotadoException("Estoque insuficiente de '" + nome
                    + "': solicitado " + qtd + ", disponível " + quantidade + ".");
        }
        quantidade -= qtd;
    }

    public void reporEstoque(int qtd) {
        if (qtd <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser positiva.");
        }
        quantidade += qtd;
    }

    // ---------- Getters e setters com validação ----------

    public int getCodigo() {
        return codigo;
    }

    public final void setCodigo(int codigo) {
        if (codigo <= 0) {
            throw new IllegalArgumentException("Código deve ser maior que zero.");
        }
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public final void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public double getPrecoBase() {
        return precoBase;
    }

    public final void setPrecoBase(double precoBase) {
        if (precoBase < 0) {
            throw new IllegalArgumentException("Preço não pode ser negativo.");
        }
        this.precoBase = precoBase;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public final void setQuantidade(int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("Quantidade não pode ser negativa.");
        }
        this.quantidade = quantidade;
    }

    // ---------- Utilitários ----------

    public static String moeda(double valor) {
        return String.format(Locale.forLanguageTag("pt-BR"), "R$ %,.2f", valor);
    }

    @Override
    public String toString() {
        return String.format("[%d] %-22s %-10s Base: %-12s Final: %-12s Qtd: %d",
                codigo, nome, getCategoria(), moeda(precoBase), moeda(calcularPrecoFinal()), quantidade);
    }
}
