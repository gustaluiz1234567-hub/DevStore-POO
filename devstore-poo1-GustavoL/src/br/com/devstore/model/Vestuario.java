package br.com.devstore.model;

import br.com.devstore.interfaces.Promocional;

/** Produto de vestuário: possui tamanho, material e desconto promocional próprio. */
public class Vestuario extends Produto implements Promocional {

    private String tamanho;
    private String material;
    private double descontoPromocional; // percentual 0..100
    private double percentualCupom;

    public Vestuario(int codigo, String nome, double precoBase, int quantidade,
                     String tamanho, String material, double descontoPromocional) {
        super(codigo, nome, precoBase, quantidade);
        setTamanho(tamanho);
        setMaterial(material);
        setDescontoPromocional(descontoPromocional);
    }

    public String getTamanho() {
        return tamanho;
    }

    public final void setTamanho(String tamanho) {
        if (tamanho == null || tamanho.trim().isEmpty()) {
            throw new IllegalArgumentException("Tamanho não pode ser vazio.");
        }
        this.tamanho = tamanho.trim().toUpperCase();
    }

    public String getMaterial() {
        return material;
    }

    public final void setMaterial(String material) {
        if (material == null || material.trim().isEmpty()) {
            throw new IllegalArgumentException("Material não pode ser vazio.");
        }
        this.material = material.trim();
    }

    public double getDescontoPromocional() {
        return descontoPromocional;
    }

    public final void setDescontoPromocional(double descontoPromocional) {
        if (descontoPromocional < 0 || descontoPromocional > 100) {
            throw new IllegalArgumentException("Desconto deve estar entre 0 e 100.");
        }
        this.descontoPromocional = descontoPromocional;
    }

    public double getPercentualCupom() {
        return percentualCupom;
    }

    /** Preço base com desconto promocional, e depois com o cupom (se houver). */
    @Override
    public double calcularPrecoFinal() {
        double promo = getPrecoBase() * (1 - descontoPromocional / 100.0);
        return promo * (1 - percentualCupom / 100.0);
    }

    @Override
    public void aplicarCupomDesconto(double percentual) {
        if (percentual < 0 || percentual > 100) {
            throw new IllegalArgumentException("Cupom deve estar entre 0 e 100.");
        }
        this.percentualCupom = percentual;
    }

    @Override
    public String getCategoria() {
        return "VESTUARIO";
    }

    @Override
    public String gerarNotaFiscal() {
        return String.format("NF - VESTUARIO | %s | Tam: %s | Material: %s | Promo: %.1f%% | Cupom: %.1f%% | Valor unit.: %s",
                getNome(), tamanho, material, descontoPromocional, percentualCupom, moeda(calcularPrecoFinal()));
    }

    @Override
    public String toString() {
        return super.toString() + " | Tam: " + tamanho + " | " + material;
    }
}
