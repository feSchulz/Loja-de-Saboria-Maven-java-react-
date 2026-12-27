package com.lojasaboaria.modelo;

/**
 * Tipos de movimentação de matéria-prima.
 *
 *   ENTRADA  chegou material (compra). Lançado à mão.
 *   AJUSTE   contagem física: informa quantas unidades existem e o sistema calcula a diferença.
 *   CONSUMO  usado numa produção de sabonetes. Gerado pelo sistema, nunca à mão.
 */
public enum TipoMovimentacaoMaterial {

    ENTRADA,
    AJUSTE,
    CONSUMO;

    /** Pode ser lançado pela tela? O consumo nasce só da produção. */
    public boolean ehManual() {
        return this != CONSUMO;
    }
}
