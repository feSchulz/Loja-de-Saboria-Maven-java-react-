package com.lojasaboaria.modelo;

/**
 * Matéria-prima: glicerina, óleo essencial, manteiga, embalagem...
 * A unidade diz como se conta (g, ml ou un).
 */
public class Material {

    private long id;
    private String nome;
    private String unidade;
    private int quantidadeEstoque;
    private int estoqueMinimo;
    private boolean ativo;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getUnidade() { return unidade; }
    public void setUnidade(String unidade) { this.unidade = unidade; }

    public int getQuantidadeEstoque() { return quantidadeEstoque; }
    public void setQuantidadeEstoque(int quantidadeEstoque) { this.quantidadeEstoque = quantidadeEstoque; }

    public int getEstoqueMinimo() { return estoqueMinimo; }
    public void setEstoqueMinimo(int estoqueMinimo) { this.estoqueMinimo = estoqueMinimo; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}
