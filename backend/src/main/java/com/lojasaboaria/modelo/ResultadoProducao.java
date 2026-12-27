package com.lojasaboaria.modelo;

import java.util.List;

/**
 * Resposta da produção: o sabonete com o estoque já atualizado e
 * as matérias-primas que foram consumidas (uma linha por material).
 */
public class ResultadoProducao {

    private final Produto produto;
    private final List<MovimentacaoMaterial> materiaisConsumidos;

    public ResultadoProducao(Produto produto, List<MovimentacaoMaterial> materiaisConsumidos) {
        this.produto = produto;
        this.materiaisConsumidos = materiaisConsumidos;
    }

    public Produto getProduto() { return produto; }

    public List<MovimentacaoMaterial> getMateriaisConsumidos() { return materiaisConsumidos; }
}
