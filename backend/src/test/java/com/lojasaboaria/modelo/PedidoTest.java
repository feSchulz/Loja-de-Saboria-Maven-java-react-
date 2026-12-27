package com.lojasaboaria.modelo;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Testa o cálculo do total do pedido (regra pura, sem banco). */
class PedidoTest {

    @Test
    void totalEhASomaDosSubtotaisDosItens() {
        ItemPedido lavanda = item(new BigDecimal("12.00"), 2);   // 24.00
        ItemPedido alecrim = item(new BigDecimal("14.50"), 3);   // 43.50

        Pedido pedido = new Pedido();
        pedido.setItens(java.util.List.of(lavanda, alecrim));
        pedido.calcularTotal();

        assertEquals(new BigDecimal("67.50"), pedido.getValorTotal());
    }

    @Test
    void pedidoSemItensTemTotalZero() {
        Pedido pedido = new Pedido();
        pedido.calcularTotal();

        assertEquals(0, BigDecimal.ZERO.compareTo(pedido.getValorTotal()));
    }

    private static ItemPedido item(BigDecimal precoUnitario, int quantidade) {
        ItemPedido item = new ItemPedido();
        item.setPrecoUnitario(precoUnitario);
        item.setQuantidade(quantidade);
        return item;
    }
}
