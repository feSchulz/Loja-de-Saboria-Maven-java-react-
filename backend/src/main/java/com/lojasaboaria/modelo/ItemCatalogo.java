package com.lojasaboaria.modelo;

import java.math.BigDecimal;

/**
 * Um sabonete como o CLIENTE vê no catálogo.
 *
 * Não tem a quantidade em estoque de propósito: o cliente só precisa saber se
 * ainda pode comprar (disponivel) e não o número exato de unidades.
 */
public class ItemCatalogo {

    private long id;
    private String nome;
    private String descricao;
    private String essencia;
    private BigDecimal precoVenda;
    private boolean disponivel;
    private boolean temFoto;
    /** Muda sempre que a foto é trocada (momento em ms); o front põe no endereço da imagem. */
    private Long fotoVersao;

    public Long getFotoVersao() { return fotoVersao; }
    public void setFotoVersao(Long fotoVersao) { this.fotoVersao = fotoVersao; }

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

    public boolean isDisponivel() { return disponivel; }
    public void setDisponivel(boolean disponivel) { this.disponivel = disponivel; }

    public boolean isTemFoto() { return temFoto; }
    public void setTemFoto(boolean temFoto) { this.temFoto = temFoto; }
}
