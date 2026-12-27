package com.lojasaboaria.modelo;

import java.math.BigDecimal;

/**
 * Um sabonete do catálogo da loja.
 *
 * POJO = "Plain Old Java Object": uma classe só com campos, getters e setters.
 * O Gson converte esta classe para JSON usando os NOMES dos campos, então
 * "precoVenda" aqui vira "precoVenda" no JSON. Nenhuma anotação é necessária.
 */
public class Produto {

    private long id;
    private String nome;
    private String descricao;
    private String essencia;          // ex.: lavanda, alecrim, coco
    private BigDecimal precoVenda;    // BigDecimal (e não double) para dinheiro: sem erros de arredondamento
    private int quantidadeEstoque;    // unidades disponíveis
    private int estoqueMinimo;        // abaixo disso o painel mostra alerta
    private boolean ativo;            // "exclusão" lógica: o produto some da loja, mas os pedidos antigos continuam válidos

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getEssencia() { return essencia; }
    public void setEssencia(String essencia) { this.essencia = essencia; }

    public BigDecimal getPrecoVenda() { return precoVenda; }
    public void setPrecoVenda(BigDecimal precoVenda) { this.precoVenda = precoVenda; }

    public int getQuantidadeEstoque() { return quantidadeEstoque; }
    public void setQuantidadeEstoque(int quantidadeEstoque) { this.quantidadeEstoque = quantidadeEstoque; }

    public int getEstoqueMinimo() { return estoqueMinimo; }
    public void setEstoqueMinimo(int estoqueMinimo) { this.estoqueMinimo = estoqueMinimo; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}
