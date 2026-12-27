package com.lojasaboaria.servico;

import com.lojasaboaria.config.Transacao;
import com.lojasaboaria.erro.ErroAplicacao;
import com.lojasaboaria.modelo.ItemReceita;
import com.lojasaboaria.modelo.Material;
import com.lojasaboaria.modelo.MovimentacaoMaterial;
import com.lojasaboaria.modelo.NovaProducao;
import com.lojasaboaria.modelo.Produto;
import com.lojasaboaria.modelo.ResultadoProducao;
import com.lojasaboaria.modelo.TipoMovimentacao;
import com.lojasaboaria.modelo.TipoMovimentacaoMaterial;
import com.lojasaboaria.repositorio.MaterialRepositorio;
import com.lojasaboaria.repositorio.ProdutoRepositorio;
import com.lojasaboaria.repositorio.ReceitaRepositorio;
import com.lojasaboaria.util.Validacao;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Produção de sabonetes: a etapa que transforma matéria-prima em produto pronto.
 *
 * Numa única transação:
 *   1. trava o sabonete e confere a receita;
 *   2. trava cada matéria-prima e confere se o saldo cobre a produção inteira;
 *   3. dá baixa nas matérias-primas (CONSUMO) e soma o sabonete pronto (ENTRADA).
 * Se faltar qualquer matéria-prima, nada é gasto e a produção é recusada (409).
 */
public class ProducaoServico {

    /** Limite por produção, para uma digitação errada não gastar o estoque inteiro. */
    private static final int LIMITE_POR_PRODUCAO = 1000;

    private final DataSource dataSource;
    private final ProdutoRepositorio produtos;
    private final MaterialRepositorio materiais;
    private final ReceitaRepositorio receitas;
    private final ControleEstoque controleProdutos;
    private final ControleMateriais controleMateriais;

    public ProducaoServico(DataSource dataSource, ProdutoRepositorio produtos, MaterialRepositorio materiais,
                           ReceitaRepositorio receitas, ControleEstoque controleProdutos,
                           ControleMateriais controleMateriais) {
        this.dataSource = dataSource;
        this.produtos = produtos;
        this.materiais = materiais;
        this.receitas = receitas;
        this.controleProdutos = controleProdutos;
        this.controleMateriais = controleMateriais;
    }

    public ResultadoProducao produzir(NovaProducao dados) throws SQLException {
        int quantidade = Validacao.inteiroPositivo(dados.getQuantidade(), "quantidade");
        if (quantidade > LIMITE_POR_PRODUCAO) {
            throw new ErroAplicacao(400, "Produza no máximo " + LIMITE_POR_PRODUCAO + " unidades por vez.");
        }

        return Transacao.executar(dataSource, conexao -> {
            // 1) Sabonete travado e receita conferida.
            Produto produto = produtos.buscarPorIdComTrava(conexao, dados.getProdutoId())
                    .orElseThrow(() -> new ErroAplicacao(404, "Produto não encontrado."));
            if (!produto.isAtivo()) {
                throw new ErroAplicacao(400, "O produto '" + produto.getNome() + "' está inativo.");
            }
            List<ItemReceita> receita = receitas.listarPorProduto(conexao, produto.getId());
            if (receita.isEmpty()) {
                throw new ErroAplicacao(400, "'" + produto.getNome()
                        + "' não tem receita cadastrada. Cadastre a receita antes de produzir.");
            }

            // 2) Trava as matérias-primas em ordem de id: evita deadlock entre produções simultâneas.
            List<ItemReceita> ordenada = receita.stream()
                    .sorted(Comparator.comparingLong(ItemReceita::getMaterialId))
                    .toList();
            Map<Long, Material> travados = new HashMap<>();
            for (ItemReceita item : ordenada) {
                Material material = materiais.buscarPorIdComTrava(conexao, item.getMaterialId())
                        .orElseThrow(() -> new ErroAplicacao(404, "Matéria-prima não encontrada."));
                travados.put(material.getId(), material);
            }

            List<String> faltas = faltas(quantidade, ordenada, travados);
            if (!faltas.isEmpty()) {
                throw new ErroAplicacao(409, "Faltam matérias-primas para produzir " + quantidade
                        + " un. de '" + produto.getNome() + "': " + String.join("; ", faltas) + ".");
            }

            // 3) Dá baixa nos materiais e soma o sabonete pronto.
            List<MovimentacaoMaterial> consumos = new ArrayList<>();
            for (ItemReceita item : ordenada) {
                Material material = travados.get(item.getMaterialId());
                int gasto = item.getQuantidade() * quantidade;
                consumos.add(controleMateriais.aplicar(conexao, material, TipoMovimentacaoMaterial.CONSUMO,
                        -gasto, produto.getId(), "Produção de " + quantidade + " un. de " + produto.getNome()));
            }
            controleProdutos.aplicar(conexao, produto, TipoMovimentacao.ENTRADA, quantidade, null,
                    "Produção: " + quantidade + " un.");

            Produto atualizado = produtos.buscarPorId(conexao, produto.getId())
                    .orElseThrow(() -> new ErroAplicacao(404, "Produto não encontrado."));
            return new ResultadoProducao(atualizado, consumos);
        });
    }

    /**
     * Lista o que falta para a produção. Método puro (sem banco), testável.
     * Ex.: "Glicerina (precisa 600 g, tem 200 g)".
     */
    static List<String> faltas(int quantidade, List<ItemReceita> receita, Map<Long, Material> materiaisTravados) {
        List<String> lista = new ArrayList<>();
        for (ItemReceita item : receita) {
            Material material = materiaisTravados.get(item.getMaterialId());
            int precisa = item.getQuantidade() * quantidade;
            int tem = material == null ? 0 : material.getQuantidadeEstoque();
            if (precisa > tem) {
                lista.add(item.getMaterialNome() + " (precisa " + precisa + " " + item.getUnidade()
                        + ", tem " + tem + " " + item.getUnidade() + ")");
            }
        }
        return lista;
    }
}
