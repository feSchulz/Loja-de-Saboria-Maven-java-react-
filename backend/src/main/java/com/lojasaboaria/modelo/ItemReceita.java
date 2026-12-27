package com.lojasaboaria.modelo;

/**
 * Uma linha da receita: "para 1 sabonete, usar {quantidade} {unidade} de {material}".
 *
 * materialNome e unidade vêm do JOIN com a tabela de matérias-primas, só para mostrar na tela.
 * Ao SALVAR uma receita, o cliente manda só materialId e quantidade.
 */
public class ItemReceita {

    private long materialId;
    private String materialNome;
    private String unidade;
    private int quantidade;

    public long getMaterialId() { return materialId; }
    public void setMaterialId(long materialId) { this.materialId = materialId; }

    public String getMaterialNome() { return materialNome; }
    public void setMaterialNome(String materialNome) { this.materialNome = materialNome; }

    public String getUnidade() { return unidade; }
    public void setUnidade(String unidade) { this.unidade = unidade; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }
}
