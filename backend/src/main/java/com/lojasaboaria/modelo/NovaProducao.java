package com.lojasaboaria.modelo;

/**
 * Corpo do JSON para produzir sabonetes:
 *
 * { "produtoId": 1, "quantidade": 10 }
 *
 * Produzir dá baixa nas matérias-primas da receita e soma o sabonete pronto no estoque.
 */
public class NovaProducao {

    private long produtoId;
    private int quantidade;

    public long getProdutoId() { return produtoId; }
    public void setProdutoId(long produtoId) { this.produtoId = produtoId; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }
}
