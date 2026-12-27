package com.lojasaboaria.modelo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testa o fluxo de status do pedido. Não precisa de banco: é só regra pura.
 * @Test marca um método como teste; o Maven roda todos em "mvn test".
 */
class StatusPedidoTest {

    @Test
    void abertoPodeSerPagoOuCancelado() {
        assertTrue(StatusPedido.ABERTO.podeIrPara(StatusPedido.PAGO));
        assertTrue(StatusPedido.ABERTO.podeIrPara(StatusPedido.CANCELADO));
    }

    @Test
    void abertoNaoPulaDiretoParaEnviado() {
        assertFalse(StatusPedido.ABERTO.podeIrPara(StatusPedido.ENVIADO));
        assertFalse(StatusPedido.ABERTO.podeIrPara(StatusPedido.ENTREGUE));
    }

    @Test
    void fluxoNormalVaiAteEntregue() {
        assertTrue(StatusPedido.PAGO.podeIrPara(StatusPedido.ENVIADO));
        assertTrue(StatusPedido.ENVIADO.podeIrPara(StatusPedido.ENTREGUE));
    }

    @Test
    void enviadoNaoPodeMaisSerCancelado() {
        assertFalse(StatusPedido.ENVIADO.podeIrPara(StatusPedido.CANCELADO));
    }

    @Test
    void entregueECanceladoSaoEstadosFinais() {
        for (StatusPedido destino : StatusPedido.values()) {
            assertFalse(StatusPedido.ENTREGUE.podeIrPara(destino), "ENTREGUE -> " + destino);
            assertFalse(StatusPedido.CANCELADO.podeIrPara(destino), "CANCELADO -> " + destino);
        }
    }

    @Test
    void estaEmAndamentoSoParaStatusAbertos() {
        assertTrue(StatusPedido.ABERTO.estaEmAndamento());
        assertTrue(StatusPedido.PAGO.estaEmAndamento());
        assertTrue(StatusPedido.ENVIADO.estaEmAndamento());
        assertFalse(StatusPedido.ENTREGUE.estaEmAndamento());
        assertFalse(StatusPedido.CANCELADO.estaEmAndamento());
    }
}
