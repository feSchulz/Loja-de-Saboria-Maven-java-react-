package com.lojasaboaria.modelo;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Números para o painel: totais, pedidos por status e faturamento.
 * Montado pelo PedidoServico com consultas agregadas (COUNT, SUM, GROUP BY).
 */
public class Resumo {

    private int totalPedidos;
    private int pedidosEmAndamento;
    private Map<String, Integer> porStatus;       // ex.: {"ABERTO": 2, "PAGO": 0, ...}
    private BigDecimal faturamentoTotal;          // soma dos pedidos que não foram cancelados
    private int produtosComEstoqueBaixo;

    public int getTotalPedidos() { return totalPedidos; }
    public void setTotalPedidos(int totalPedidos) { this.totalPedidos = totalPedidos; }

    public int getPedidosEmAndamento() { return pedidosEmAndamento; }
    public void setPedidosEmAndamento(int pedidosEmAndamento) { this.pedidosEmAndamento = pedidosEmAndamento; }

    public Map<String, Integer> getPorStatus() { return porStatus; }
    public void setPorStatus(Map<String, Integer> porStatus) { this.porStatus = porStatus; }

    public BigDecimal getFaturamentoTotal() { return faturamentoTotal; }
    public void setFaturamentoTotal(BigDecimal faturamentoTotal) { this.faturamentoTotal = faturamentoTotal; }

    public int getProdutosComEstoqueBaixo() { return produtosComEstoqueBaixo; }
    public void setProdutosComEstoqueBaixo(int produtosComEstoqueBaixo) { this.produtosComEstoqueBaixo = produtosComEstoqueBaixo; }
}
