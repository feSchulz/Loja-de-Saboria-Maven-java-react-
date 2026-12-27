package com.lojasaboaria.servico;

import com.lojasaboaria.config.Transacao;
import com.lojasaboaria.erro.ErroAplicacao;
import com.lojasaboaria.modelo.ItemPedido;
import com.lojasaboaria.modelo.NovoPedido;
import com.lojasaboaria.modelo.Pedido;
import com.lojasaboaria.modelo.Produto;
import com.lojasaboaria.modelo.Resumo;
import com.lojasaboaria.modelo.StatusPedido;
import com.lojasaboaria.modelo.TipoMovimentacao;
import com.lojasaboaria.repositorio.PedidoRepositorio;
import com.lojasaboaria.repositorio.ProdutoRepositorio;
import com.lojasaboaria.util.Validacao;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Regras de negócio dos pedidos. É aqui que a loja "pensa":
 *  - criar um pedido BAIXA o estoque (saída registrada no histórico, tudo numa transação);
 *  - cancelar um pedido DEVOLVE o estoque (devolução registrada no histórico);
 *  - o status só muda seguindo o fluxo permitido (ver StatusPedido).
 */
public class PedidoServico {

    private final DataSource dataSource;
    private final PedidoRepositorio pedidos;
    private final ProdutoRepositorio produtos;
    private final ControleEstoque controle;

    public PedidoServico(DataSource dataSource, PedidoRepositorio pedidos,
                         ProdutoRepositorio produtos, ControleEstoque controle) {
        this.dataSource = dataSource;
        this.pedidos = pedidos;
        this.produtos = produtos;
        this.controle = controle;
    }

    /** Lista pedidos. Se "filtro" for null, traz todos os status. */
    public List<Pedido> listar(StatusPedido filtro) throws SQLException {
        return Transacao.executar(dataSource, conexao -> pedidos.listar(conexao, filtro));
    }

    public Pedido buscar(long id) throws SQLException {
        return Transacao.executar(dataSource, conexao -> buscarOuFalhar(conexao, id, false));
    }

    /**
     * Cria um pedido. Passos (tudo ou nada, dentro de UMA transação):
     *   1. valida os dados do cliente e dos itens;
     *   2. para cada item: trava o produto, confere se está ativo e se há estoque;
     *   3. grava o pedido com seus itens (nome e preço "congelados");
     *   4. dá baixa no estoque de cada produto, registrando a saída ligada ao pedido.
     * Se qualquer item falhar (ex.: estoque insuficiente), NADA é gravado.
     */
    public Pedido criar(NovoPedido dados) throws SQLException {
        String clienteNome = Validacao.textoObrigatorio(dados.getClienteNome(), "clienteNome", 120);
        String clienteEmail = Validacao.textoOpcional(dados.getClienteEmail(), "clienteEmail", 160);
        if (dados.getItens() == null || dados.getItens().isEmpty()) {
            throw new ErroAplicacao(400, "O pedido precisa ter pelo menos um item.");
        }

        return Transacao.executar(dataSource, conexao -> {
            Pedido pedido = new Pedido();
            pedido.setClienteNome(clienteNome);
            pedido.setClienteEmail(clienteEmail);
            pedido.setStatus(StatusPedido.ABERTO);
            pedido.setDataCriacao(LocalDateTime.now());

            List<ItemPedido> itens = new ArrayList<>();
            List<Produto> travados = new ArrayList<>(); // mesma ordem de "itens"
            Set<Long> produtosJaUsados = new HashSet<>();

            for (NovoPedido.NovoItem pedidoItem : dados.getItens()) {
                int quantidade = Validacao.inteiroPositivo(pedidoItem.getQuantidade(), "quantidade");
                if (!produtosJaUsados.add(pedidoItem.getProdutoId())) {
                    throw new ErroAplicacao(400, "O mesmo produto apareceu duas vezes no pedido. Some as quantidades.");
                }

                // Trava a linha do produto: outro pedido simultâneo espera aqui.
                Produto produto = produtos.buscarPorIdComTrava(conexao, pedidoItem.getProdutoId())
                        .orElseThrow(() -> new ErroAplicacao(404, "Um dos produtos do pedido não existe."));

                if (!produto.isAtivo()) {
                    throw new ErroAplicacao(400, "O produto '" + produto.getNome() + "' não está mais à venda.");
                }
                if (produto.getQuantidadeEstoque() < quantidade) {
                    throw new ErroAplicacao(409, "Estoque insuficiente de '" + produto.getNome()
                            + "': pedido " + quantidade + ", disponível " + produto.getQuantidadeEstoque() + ".");
                }

                travados.add(produto);
                ItemPedido item = new ItemPedido();
                item.setProdutoId(produto.getId());
                item.setNomeProduto(produto.getNome());          // snapshot do nome
                item.setPrecoUnitario(produto.getPrecoVenda());  // snapshot do preço
                item.setQuantidade(quantidade);
                itens.add(item);
            }

            pedido.setItens(itens);
            pedido.setQuantidadeItens(itens.stream().mapToInt(ItemPedido::getQuantidade).sum());
            pedido.calcularTotal();

            // O pedido precisa existir antes, porque a movimentação de estoque aponta para ele.
            long id = pedidos.inserir(conexao, pedido);

            for (int i = 0; i < itens.size(); i++) {
                ItemPedido item = itens.get(i);
                controle.aplicar(conexao, travados.get(i), TipoMovimentacao.SAIDA,
                        -item.getQuantidade(), id, "Venda: pedido #" + id);
            }
            return buscarOuFalhar(conexao, id, false);
        });
    }

    /**
     * Muda o status do pedido seguindo o fluxo permitido.
     * Ao cancelar, devolve ao estoque a quantidade de cada item (movimentação DEVOLUCAO).
     */
    public Pedido alterarStatus(long id, StatusPedido novoStatus) throws SQLException {
        return Transacao.executar(dataSource, conexao -> {
            // travar=true: ninguém mais muda este pedido enquanto esta transação não terminar.
            Pedido atual = buscarOuFalhar(conexao, id, true);

            if (!atual.getStatus().podeIrPara(novoStatus)) {
                throw new ErroAplicacao(409, "Não é possível mudar o pedido de "
                        + atual.getStatus() + " para " + novoStatus + ".");
            }

            if (novoStatus == StatusPedido.CANCELADO) {
                for (ItemPedido item : atual.getItens()) {
                    Produto produto = produtos.buscarPorIdComTrava(conexao, item.getProdutoId())
                            .orElseThrow(() -> new ErroAplicacao(404, "Um dos produtos do pedido não existe mais."));
                    controle.aplicar(conexao, produto, TipoMovimentacao.DEVOLUCAO,
                            item.getQuantidade(), id, "Cancelamento: pedido #" + id);
                }
            }

            pedidos.atualizarStatus(conexao, id, novoStatus);
            return buscarOuFalhar(conexao, id, false);
        });
    }

    /** Números para o painel, calculados no banco com COUNT, SUM e GROUP BY. */
    public Resumo resumo() throws SQLException {
        return Transacao.executar(dataSource, conexao -> {
            Map<StatusPedido, Integer> porStatus = pedidos.contarPorStatus(conexao);

            Resumo resumo = new Resumo();
            Map<String, Integer> porNome = new LinkedHashMap<>();
            int total = 0;
            int emAndamento = 0;
            for (StatusPedido status : StatusPedido.values()) {
                int quantidade = porStatus.getOrDefault(status, 0);
                porNome.put(status.name(), quantidade);
                total += quantidade;
                if (status.estaEmAndamento()) {
                    emAndamento += quantidade;
                }
            }
            resumo.setPorStatus(porNome);
            resumo.setTotalPedidos(total);
            resumo.setPedidosEmAndamento(emAndamento);
            resumo.setFaturamentoTotal(pedidos.faturamentoTotal(conexao));
            resumo.setProdutosComEstoqueBaixo(produtos.contarEstoqueBaixo(conexao));
            return resumo;
        });
    }

    /** Busca o pedido com itens ou lança 404. "travar" repassa o UPDLOCK ao repositório. */
    private Pedido buscarOuFalhar(Connection conexao, long id, boolean travar) throws SQLException {
        return pedidos.buscarPorId(conexao, id, travar)
                .orElseThrow(() -> new ErroAplicacao(404, "Pedido não encontrado."));
    }
}
