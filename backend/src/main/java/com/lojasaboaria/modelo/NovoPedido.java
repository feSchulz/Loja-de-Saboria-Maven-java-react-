package com.lojasaboaria.modelo;

import java.util.List;

/**
 * DTO (Data Transfer Object) de entrada: o JSON que o front envia para criar um pedido.
 *
 * Exemplo de corpo:
 * {
 *   "clienteNome": "Ana",
 *   "clienteEmail": "ana@email.com",
 *   "itens": [ { "produtoId": 1, "quantidade": 2 } ]
 * }
 *
 * Não é uma entidade do banco: é só a "forma" do que chega pela rede.
 */
public class NovoPedido {

    private String clienteNome;
    private String clienteEmail;
    private List<NovoItem> itens;

    public String getClienteNome() { return clienteNome; }
    public void setClienteNome(String clienteNome) { this.clienteNome = clienteNome; }

    public String getClienteEmail() { return clienteEmail; }
    public void setClienteEmail(String clienteEmail) { this.clienteEmail = clienteEmail; }

    public List<NovoItem> getItens() { return itens; }
    public void setItens(List<NovoItem> itens) { this.itens = itens; }

    /** Um item do pedido vindo do JSON. */
    public static class NovoItem {
        private long produtoId;
        private int quantidade;

        public long getProdutoId() { return produtoId; }
        public void setProdutoId(long produtoId) { this.produtoId = produtoId; }

        public int getQuantidade() { return quantidade; }
        public void setQuantidade(int quantidade) { this.quantidade = quantidade; }
    }
}
