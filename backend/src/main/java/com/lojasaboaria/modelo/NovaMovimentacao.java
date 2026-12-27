package com.lojasaboaria.modelo;

/**
 * Corpo do JSON para lançar uma movimentação à mão:
 *
 * { "produtoId": 1, "tipo": "ENTRADA", "quantidade": 10, "motivo": "Compra de cera" }
 *
 * No tipo AJUSTE, "quantidade" é a CONTAGEM (quantas unidades existem agora),
 * e não a diferença. O sistema calcula a diferença sozinho.
 */
public class NovaMovimentacao {

    private long produtoId;
    private String tipo;
    private int quantidade;
    private String motivo;

    public long getProdutoId() { return produtoId; }
    public void setProdutoId(long produtoId) { this.produtoId = produtoId; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
}
