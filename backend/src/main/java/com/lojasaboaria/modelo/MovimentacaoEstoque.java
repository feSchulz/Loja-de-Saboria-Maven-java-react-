package com.lojasaboaria.modelo;

import java.time.LocalDateTime;

/**
 * Uma linha do histórico de estoque. Ex.: "Lavanda: -2 em 20/12, venda do pedido #5, saldo 38".
 */
public class MovimentacaoEstoque {

    private long id;
    private long produtoId;
    private String produtoNome;      // vem do JOIN com produtos, só para mostrar na tela
    private TipoMovimentacao tipo;
    private int variacao;            // com sinal: + entrou, - saiu
    private int saldoApos;           // estoque depois desta operação
    private String motivo;           // texto livre (opcional, obrigatório no ajuste)
    private Long pedidoId;           // preenchido quando veio de um pedido (venda ou cancelamento)
    private LocalDateTime dataHora;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getProdutoId() { return produtoId; }
    public void setProdutoId(long produtoId) { this.produtoId = produtoId; }

    public String getProdutoNome() { return produtoNome; }
    public void setProdutoNome(String produtoNome) { this.produtoNome = produtoNome; }

    public TipoMovimentacao getTipo() { return tipo; }
    public void setTipo(TipoMovimentacao tipo) { this.tipo = tipo; }

    public int getVariacao() { return variacao; }
    public void setVariacao(int variacao) { this.variacao = variacao; }

    public int getSaldoApos() { return saldoApos; }
    public void setSaldoApos(int saldoApos) { this.saldoApos = saldoApos; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public Long getPedidoId() { return pedidoId; }
    public void setPedidoId(Long pedidoId) { this.pedidoId = pedidoId; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
}
