package com.lojasaboaria.modelo;

import java.math.BigDecimal;

/**
 * Uma linha do pedido: quantos sabonetes de um tipo foram comprados.
 *
 * Guardamos o NOME e o PREÇO do produto no momento da compra. Assim, se o preço
 * do sabonete mudar amanhã, o pedido de hoje continua mostrando o valor certo.
 * Isso se chama "snapshot" (foto do dado naquele instante).
 */
public class ItemPedido {

    private long id;
    private long pedidoId;
    private long produtoId;
    private String nomeProduto;       // cópia do nome na hora da compra
    private int quantidade;
    private BigDecimal precoUnitario; // cópia do preço na hora da compra

    /** Valor desta linha = preço unitário x quantidade. Método (não campo): não vai para o JSON. */
    public BigDecimal subtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getPedidoId() { return pedidoId; }
    public void setPedidoId(long pedidoId) { this.pedidoId = pedidoId; }

    public long getProdutoId() { return produtoId; }
    public void setProdutoId(long produtoId) { this.produtoId = produtoId; }

    public String getNomeProduto() { return nomeProduto; }
    public void setNomeProduto(String nomeProduto) { this.nomeProduto = nomeProduto; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

    public BigDecimal getPrecoUnitario() { return precoUnitario; }
    public void setPrecoUnitario(BigDecimal precoUnitario) { this.precoUnitario = precoUnitario; }
}
