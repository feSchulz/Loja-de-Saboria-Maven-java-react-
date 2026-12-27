package com.lojasaboaria.modelo;

/**
 * Tipos de movimentação de estoque.
 *
 *   ENTRADA    chegou produto (compra, produção). Lançado à mão na tela.
 *   SAIDA      baixa manual (perda, uso interno). Lançada à mão na tela.
 *   AJUSTE     contagem física: informa quantas unidades existem e o sistema calcula a diferença.
 *   DEVOLUCAO  o pedido foi cancelado e os sabonetes voltaram. Gerada pelo sistema, nunca à mão.
 *
 * A venda (baixa ao criar pedido) também gera SAIDA, mas é lançada pelo PedidoServico.
 */
public enum TipoMovimentacao {

    ENTRADA,
    SAIDA,
    DEVOLUCAO,
    AJUSTE;

    /** Pode ser lançada pela tela de estoque? A devolução nasce só do cancelamento de pedido. */
    public boolean ehManual() {
        return this != DEVOLUCAO;
    }
}
