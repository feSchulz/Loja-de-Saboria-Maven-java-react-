package com.lojasaboaria.modelo;

/**
 * Os status de um pedido e as mudanças permitidas entre eles.
 *
 * Fluxo normal:  ABERTO -> PAGO -> ENVIADO -> ENTREGUE
 * Cancelamento:  ABERTO ou PAGO -> CANCELADO (devolve o estoque)
 *
 * Um enum é uma lista fechada de valores. Use enum sempre que o conjunto de
 * opções for fixo: evita "string mágica" espalhada pelo código.
 */
public enum StatusPedido {

    ABERTO,
    PAGO,
    ENVIADO,
    ENTREGUE,
    CANCELADO;

    /**
     * Diz se é permitido mudar deste status para o "novo".
     * O switch com "->" é a forma moderna (Java 14+) de escrever um switch sem "break".
     */
    public boolean podeIrPara(StatusPedido novo) {
        return switch (this) {
            case ABERTO -> novo == PAGO || novo == CANCELADO;
            case PAGO -> novo == ENVIADO || novo == CANCELADO;
            case ENVIADO -> novo == ENTREGUE;
            case ENTREGUE, CANCELADO -> false; // estados finais: não mudam mais
        };
    }

    /** Pedido que ainda não foi entregue nem cancelado (conta como "em andamento"). */
    public boolean estaEmAndamento() {
        return this == ABERTO || this == PAGO || this == ENVIADO;
    }
}
