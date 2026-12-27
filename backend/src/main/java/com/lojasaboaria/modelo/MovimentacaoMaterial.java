package com.lojasaboaria.modelo;

import java.time.LocalDateTime;

/**
 * Uma linha do histórico de matéria-prima. Ex.: "Glicerina: -60 g, produção de 1 sabonete de lavanda, saldo 1940".
 */
public class MovimentacaoMaterial {

    private long id;
    private long materialId;
    private String materialNome;     // vem do JOIN com materiais, só para mostrar na tela
    private String unidade;
    private TipoMovimentacaoMaterial tipo;
    private int variacao;            // com sinal: + entrou, - saiu
    private int saldoApos;
    private String motivo;
    private Long produtoId;          // sabonete da produção, quando for CONSUMO
    private LocalDateTime dataHora;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getMaterialId() { return materialId; }
    public void setMaterialId(long materialId) { this.materialId = materialId; }

    public String getMaterialNome() { return materialNome; }
    public void setMaterialNome(String materialNome) { this.materialNome = materialNome; }

    public String getUnidade() { return unidade; }
    public void setUnidade(String unidade) { this.unidade = unidade; }

    public TipoMovimentacaoMaterial getTipo() { return tipo; }
    public void setTipo(TipoMovimentacaoMaterial tipo) { this.tipo = tipo; }

    public int getVariacao() { return variacao; }
    public void setVariacao(int variacao) { this.variacao = variacao; }

    public int getSaldoApos() { return saldoApos; }
    public void setSaldoApos(int saldoApos) { this.saldoApos = saldoApos; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public Long getProdutoId() { return produtoId; }
    public void setProdutoId(Long produtoId) { this.produtoId = produtoId; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
}
