package com.lojasaboaria.modelo;

import java.math.BigDecimal;

/**
 * Números do topo da aba Estoque: quanto há, quanto vale e o que precisa de atenção.
 */
public class ResumoEstoque {

    private int produtosAtivos;
    private int unidadesEmEstoque;
    private BigDecimal valorEmEstoque;      // soma de precoVenda x quantidade (valor de venda)
    private int produtosComEstoqueBaixo;    // quantidade <= mínimo, mas ainda com alguma unidade
    private int produtosZerados;            // quantidade = 0

    public int getProdutosAtivos() { return produtosAtivos; }
    public void setProdutosAtivos(int produtosAtivos) { this.produtosAtivos = produtosAtivos; }

    public int getUnidadesEmEstoque() { return unidadesEmEstoque; }
    public void setUnidadesEmEstoque(int unidadesEmEstoque) { this.unidadesEmEstoque = unidadesEmEstoque; }

    public BigDecimal getValorEmEstoque() { return valorEmEstoque; }
    public void setValorEmEstoque(BigDecimal valorEmEstoque) { this.valorEmEstoque = valorEmEstoque; }

    public int getProdutosComEstoqueBaixo() { return produtosComEstoqueBaixo; }
    public void setProdutosComEstoqueBaixo(int produtosComEstoqueBaixo) { this.produtosComEstoqueBaixo = produtosComEstoqueBaixo; }

    public int getProdutosZerados() { return produtosZerados; }
    public void setProdutosZerados(int produtosZerados) { this.produtosZerados = produtosZerados; }
}
