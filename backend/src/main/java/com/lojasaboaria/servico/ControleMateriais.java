package com.lojasaboaria.servico;

import com.lojasaboaria.modelo.Material;
import com.lojasaboaria.modelo.MovimentacaoMaterial;
import com.lojasaboaria.modelo.TipoMovimentacaoMaterial;
import com.lojasaboaria.repositorio.MaterialRepositorio;
import com.lojasaboaria.repositorio.MovimentacaoMaterialRepositorio;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * ÚNICO ponto por onde o saldo de matéria-prima muda. Entrada, ajuste e consumo
 * na produção passam aqui, e o saldo e o histórico são gravados juntos.
 *
 * Mesma ideia do ControleEstoque (dos produtos prontos). Precisa ser chamado dentro
 * de uma transação, com a matéria-prima já travada.
 */
public class ControleMateriais {

    private final MaterialRepositorio materiais;
    private final MovimentacaoMaterialRepositorio movimentacoes;

    public ControleMateriais(MaterialRepositorio materiais, MovimentacaoMaterialRepositorio movimentacoes) {
        this.materiais = materiais;
        this.movimentacoes = movimentacoes;
    }

    /**
     * @param travado   matéria-prima travada, com o saldo atual
     * @param variacao  quanto muda, com sinal (+ entrou, - saiu)
     * @param produtoId sabonete da produção, ou null
     */
    public MovimentacaoMaterial aplicar(Connection conexao, Material travado, TipoMovimentacaoMaterial tipo,
                                        int variacao, Long produtoId, String motivo) throws SQLException {
        materiais.alterarEstoque(conexao, travado.getId(), variacao);

        MovimentacaoMaterial movimentacao = new MovimentacaoMaterial();
        movimentacao.setMaterialId(travado.getId());
        movimentacao.setMaterialNome(travado.getNome());
        movimentacao.setUnidade(travado.getUnidade());
        movimentacao.setTipo(tipo);
        movimentacao.setVariacao(variacao);
        movimentacao.setSaldoApos(travado.getQuantidadeEstoque() + variacao);
        movimentacao.setMotivo(motivo);
        movimentacao.setProdutoId(produtoId);
        movimentacao.setDataHora(LocalDateTime.now());
        movimentacao.setId(movimentacoes.inserir(conexao, movimentacao));
        return movimentacao;
    }
}
