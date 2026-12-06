package br.com.devstore.model;

import br.com.devstore.interfaces.Promocional;

/** Produto eletrônico: sofre taxa de importação e possui garantia em meses. */
public class Eletronico extends Produto implements Promocional {

    public static final double TAXA_IMPORTACAO = 0.15; // 15%

    private int mesesGarantia;
    private double percentualCupom;

    public Eletronico(int codigo, String nome, double precoBase, int quantidade, int mesesGarantia) {
        super(codigo, nome, precoBase, quantidade);
        setMesesGarantia(mesesGarantia);
    }

    public int getMesesGarantia() {
        return mesesGarantia;
    }

    public final void setMesesGarantia(int mesesGarantia) {
        if (mesesGarantia < 0) {
            throw new IllegalArgumentException("Garantia não pode ser negativa.");
        }
        this.mesesGarantia = mesesGarantia;
    }

    public double getPercentualCupom() {
        return percentualCupom;
    }

    /** Preço base + taxa de importação, menos o cupom (se houver). */
    @Override
    public double calcularPrecoFinal() {
        double comTaxa = getPrecoBase() * (1 + TAXA_IMPORTACAO);
        return comTaxa * (1 - percentualCupom / 100.0);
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
        return "ELETRONICO";
    }

    @Override
    public String gerarNotaFiscal() {
        return String.format("NF - ELETRONICO | %s | Garantia: %d meses | Imposto importação: %.0f%% | Cupom: %.1f%% | Valor unit.: %s",
                getNome(), mesesGarantia, TAXA_IMPORTACAO * 100, percentualCupom, moeda(calcularPrecoFinal()));
    }

    @Override
    public String toString() {
        return super.toString() + " | Garantia: " + mesesGarantia + "m";
    }
}
