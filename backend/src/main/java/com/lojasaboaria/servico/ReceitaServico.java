package com.lojasaboaria.servico;

import com.lojasaboaria.config.Transacao;
import com.lojasaboaria.erro.ErroAplicacao;
import com.lojasaboaria.modelo.ItemReceita;
import com.lojasaboaria.repositorio.MaterialRepositorio;
import com.lojasaboaria.repositorio.ProdutoRepositorio;
import com.lojasaboaria.repositorio.ReceitaRepositorio;
import com.lojasaboaria.util.Validacao;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Receita de um sabonete: quanto de cada matéria-prima entra em uma unidade.
 * Salvar a receita troca a inteira (apaga a antiga e grava a nova), numa transação.
 */
public class ReceitaServico {

    private final DataSource dataSource;
    private final ProdutoRepositorio produtos;
    private final MaterialRepositorio materiais;
    private final ReceitaRepositorio receitas;

    public ReceitaServico(DataSource dataSource, ProdutoRepositorio produtos,
                          MaterialRepositorio materiais, ReceitaRepositorio receitas) {
        this.dataSource = dataSource;
        this.produtos = produtos;
        this.materiais = materiais;
        this.receitas = receitas;
    }

    public List<ItemReceita> listar(long produtoId) throws SQLException {
        return Transacao.executar(dataSource, conexao -> {
            verificarProduto(conexao, produtoId);
            return receitas.listarPorProduto(conexao, produtoId);
        });
    }

    public List<ItemReceita> substituir(long produtoId, List<ItemReceita> itens) throws SQLException {
        List<ItemReceita> limpos = validar(itens);
        return Transacao.executar(dataSource, conexao -> {
            verificarProduto(conexao, produtoId);
            for (ItemReceita item : limpos) {
                materiais.buscarPorId(conexao, item.getMaterialId())
                        .orElseThrow(() -> new ErroAplicacao(400, "Uma das matérias-primas da receita não existe."));
            }
            receitas.substituir(conexao, produtoId, limpos);
            return receitas.listarPorProduto(conexao, produtoId);
        });
    }

    /** Confere cada linha: matéria-prima informada, sem repetição, quantidade positiva. */
    private static List<ItemReceita> validar(List<ItemReceita> itens) {
        List<ItemReceita> limpos = new ArrayList<>();
        Set<Long> vistos = new HashSet<>();
        if (itens == null) {
            return limpos;
        }
        for (ItemReceita item : itens) {
            if (item == null || item.getMaterialId() <= 0) {
                throw new ErroAplicacao(400, "Informe a matéria-prima de cada linha da receita.");
            }
            if (!vistos.add(item.getMaterialId())) {
                throw new ErroAplicacao(400, "A mesma matéria-prima aparece mais de uma vez na receita.");
            }
            ItemReceita limpo = new ItemReceita();
            limpo.setMaterialId(item.getMaterialId());
            limpo.setQuantidade(Validacao.inteiroPositivo(item.getQuantidade(), "quantidade"));
            limpos.add(limpo);
        }
        return limpos;
    }

    private void verificarProduto(Connection conexao, long produtoId) throws SQLException {
        produtos.buscarPorId(conexao, produtoId)
                .orElseThrow(() -> new ErroAplicacao(404, "Produto não encontrado."));
    }
}
