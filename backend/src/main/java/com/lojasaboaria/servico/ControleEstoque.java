package com.lojasaboaria.servico;

import com.lojasaboaria.modelo.MovimentacaoEstoque;
import com.lojasaboaria.modelo.Produto;
import com.lojasaboaria.modelo.TipoMovimentacao;
import com.lojasaboaria.repositorio.MovimentacaoRepositorio;
import com.lojasaboaria.repositorio.ProdutoRepositorio;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * ÚNICO ponto por onde o estoque muda. Venda, cancelamento, entrada e ajuste passam aqui.
 *
 * Por que centralizar? Se cada lugar mexesse no saldo do seu jeito, em algum momento
 * alguém esqueceria de gravar o histórico. Aqui o saldo e o histórico são gravados juntos,
 * e quem chama precisa só informar O QUE aconteceu.
 *
 * Precisa ser chamado dentro de uma transação (Transacao.executar), com o produto
 * já travado por buscarPorIdComTrava. Assim o saldo lido é o saldo real.
 */
public class ControleEstoque {

    private final ProdutoRepositorio produtos;
    private final MovimentacaoRepositorio movimentacoes;

    public ControleEstoque(ProdutoRepositorio produtos, MovimentacaoRepositorio movimentacoes) {
        this.produtos = produtos;
        this.movimentacoes = movimentacoes;
    }

    /**
     * Aplica uma variação ao estoque e grava o histórico.
     *
     * @param produtoTravado produto já travado, com o saldo atual
     * @param tipo           o que aconteceu (venda, devolução, entrada...)
     * @param variacao       quanto muda, com sinal (+ entrou, - saiu)
     * @param pedidoId       pedido de origem, ou null
     * @param motivo         texto explicando a operação, ou null
     */
    public MovimentacaoEstoque aplicar(Connection conexao, Produto produtoTravado, TipoMovimentacao tipo,
                                       int variacao, Long pedidoId, String motivo) throws SQLException {
        // 1) Atualiza o saldo no próprio banco (soma atômica, sem ler e regravar).
        produtos.alterarEstoque(conexao, produtoTravado.getId(), variacao);

        // 2) Grava o histórico. O saldo novo é o lido (travado) mais a variação.
        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
        movimentacao.setProdutoId(produtoTravado.getId());
        movimentacao.setProdutoNome(produtoTravado.getNome());
        movimentacao.setTipo(tipo);
        movimentacao.setVariacao(variacao);
        movimentacao.setSaldoApos(produtoTravado.getQuantidadeEstoque() + variacao);
        movimentacao.setMotivo(motivo);
        movimentacao.setPedidoId(pedidoId);
        movimentacao.setDataHora(LocalDateTime.now());
        movimentacao.setId(movimentacoes.inserir(conexao, movimentacao));
        return movimentacao;
    }
}
