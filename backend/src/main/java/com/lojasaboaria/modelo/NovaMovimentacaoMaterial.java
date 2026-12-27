package com.lojasaboaria.modelo;

/**
 * Corpo do JSON para lançar uma entrada ou um ajuste de matéria-prima:
 *
 * { "tipo": "ENTRADA", "quantidade": 500, "motivo": "Compra de glicerina" }
 *
 * No AJUSTE, "quantidade" é a CONTAGEM (quanto existe agora).
 */
public class NovaMovimentacaoMaterial {

    private String tipo;
    private int quantidade;
    private String motivo;

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
}
