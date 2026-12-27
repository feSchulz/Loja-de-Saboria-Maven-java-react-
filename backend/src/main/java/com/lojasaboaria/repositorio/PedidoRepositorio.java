package com.lojasaboaria.repositorio;

import com.lojasaboaria.modelo.ItemPedido;
import com.lojasaboaria.modelo.Pedido;
import com.lojasaboaria.modelo.StatusPedido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Repositório de pedidos e dos itens (tabelas "pedidos" e "itens_pedido").
 */
public class PedidoRepositorio {

    /**
     * Lista pedidos sem os itens (mais leve). O total de sabonetes vem por uma
     * subconsulta: SUM(quantidade) dos itens de cada pedido.
     */
    public List<Pedido> listar(Connection conexao, StatusPedido filtro) throws SQLException {
        String sql = "SELECT p.id, p.clienteNome, p.clienteEmail, p.status, p.valorTotal, p.dataCriacao, "
                + "(SELECT COALESCE(SUM(i.quantidade), 0) FROM itens_pedido i WHERE i.pedidoId = p.id) AS quantidadeItens "
                + "FROM pedidos p "
                + (filtro != null ? "WHERE p.status = ? " : "")
                + "ORDER BY p.dataCriacao DESC, p.id DESC";
        List<Pedido> lista = new ArrayList<>();
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            if (filtro != null) {
                comando.setString(1, filtro.name());
            }
            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    lista.add(mapearPedido(resultado));
                }
            }
        }
        return lista;
    }

    /**
     * Busca um pedido COM seus itens. "travar" = true adiciona UPDLOCK, usado quando
     * vamos mudar o status (evita duas mudanças simultâneas no mesmo pedido).
     */
    public Optional<Pedido> buscarPorId(Connection conexao, long id, boolean travar) throws SQLException {
        String dica = travar ? " WITH (UPDLOCK, ROWLOCK)" : "";
        String sql = "SELECT id, clienteNome, clienteEmail, status, valorTotal, dataCriacao FROM pedidos"
                + dica + " WHERE id = ?";
        Pedido pedido;
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setLong(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                if (!resultado.next()) {
                    return Optional.empty();
                }
                pedido = mapearPedido(resultado);
            }
        }
        pedido.setItens(listarItens(conexao, id));
        pedido.setQuantidadeItens(pedido.getItens().stream().mapToInt(ItemPedido::getQuantidade).sum());
        return Optional.of(pedido);
    }

    /**
     * Grava o pedido e, em seguida, cada item. Devolve o id gerado para o pedido.
     */
    public long inserir(Connection conexao, Pedido pedido) throws SQLException {
        String sql = "INSERT INTO pedidos (clienteNome, clienteEmail, status, valorTotal, dataCriacao) "
                + "VALUES (?, ?, ?, ?, ?)";
        long idPedido;
        try (PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comando.setString(1, pedido.getClienteNome());
            comando.setString(2, pedido.getClienteEmail());
            comando.setString(3, pedido.getStatus().name());
            comando.setBigDecimal(4, pedido.getValorTotal());
            comando.setTimestamp(5, Timestamp.valueOf(pedido.getDataCriacao()));
            comando.executeUpdate();
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                chaves.next();
                idPedido = chaves.getLong(1);
            }
        }
        for (ItemPedido item : pedido.getItens()) {
            inserirItem(conexao, idPedido, item);
        }
        return idPedido;
    }

    /** Muda só o status (o estado de cancelamento/entrega é regra do serviço). */
    public void atualizarStatus(Connection conexao, long id, StatusPedido status) throws SQLException {
        try (PreparedStatement comando = conexao.prepareStatement("UPDATE pedidos SET status = ? WHERE id = ?")) {
            comando.setString(1, status.name());
            comando.setLong(2, id);
            comando.executeUpdate();
        }
    }

    /** Quantos pedidos existem em cada status (GROUP BY). Todos os status aparecem, mesmo com zero. */
    public Map<StatusPedido, Integer> contarPorStatus(Connection conexao) throws SQLException {
        Map<StatusPedido, Integer> contagem = new EnumMap<>(StatusPedido.class);
        for (StatusPedido status : StatusPedido.values()) {
            contagem.put(status, 0);
        }
        String sql = "SELECT status, COUNT(*) FROM pedidos GROUP BY status";
        try (PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                contagem.put(StatusPedido.valueOf(resultado.getString(1)), resultado.getInt(2));
            }
        }
        return contagem;
    }

    /** Soma o valor de todos os pedidos que NÃO foram cancelados. */
    public BigDecimal faturamentoTotal(Connection conexao) throws SQLException {
        String sql = "SELECT COALESCE(SUM(valorTotal), 0) FROM pedidos WHERE status <> 'CANCELADO'";
        try (PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {
            resultado.next();
            return resultado.getBigDecimal(1);
        }
    }

    private void inserirItem(Connection conexao, long idPedido, ItemPedido item) throws SQLException {
        String sql = "INSERT INTO itens_pedido (pedidoId, produtoId, nomeProduto, quantidade, precoUnitario) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setLong(1, idPedido);
            comando.setLong(2, item.getProdutoId());
            comando.setString(3, item.getNomeProduto());
            comando.setInt(4, item.getQuantidade());
            comando.setBigDecimal(5, item.getPrecoUnitario());
            comando.executeUpdate();
        }
    }

    private List<ItemPedido> listarItens(Connection conexao, long idPedido) throws SQLException {
        String sql = "SELECT id, pedidoId, produtoId, nomeProduto, quantidade, precoUnitario "
                + "FROM itens_pedido WHERE pedidoId = ? ORDER BY id";
        List<ItemPedido> itens = new ArrayList<>();
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setLong(1, idPedido);
            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    ItemPedido item = new ItemPedido();
                    item.setId(resultado.getLong("id"));
                    item.setPedidoId(resultado.getLong("pedidoId"));
                    item.setProdutoId(resultado.getLong("produtoId"));
                    item.setNomeProduto(resultado.getString("nomeProduto"));
                    item.setQuantidade(resultado.getInt("quantidade"));
                    item.setPrecoUnitario(resultado.getBigDecimal("precoUnitario"));
                    itens.add(item);
                }
            }
        }
        return itens;
    }

    private Pedido mapearPedido(ResultSet resultado) throws SQLException {
        Pedido pedido = new Pedido();
        pedido.setId(resultado.getLong("id"));
        pedido.setClienteNome(resultado.getString("clienteNome"));
        pedido.setClienteEmail(resultado.getString("clienteEmail"));
        pedido.setStatus(StatusPedido.valueOf(resultado.getString("status")));
        pedido.setValorTotal(resultado.getBigDecimal("valorTotal"));
        pedido.setDataCriacao(resultado.getTimestamp("dataCriacao").toLocalDateTime());
        // Só a listagem traz esta coluna; na busca por id ela é calculada depois.
        if (temColuna(resultado, "quantidadeItens")) {
            pedido.setQuantidadeItens(resultado.getInt("quantidadeItens"));
        }
        return pedido;
    }

    /** Verifica se o ResultSet tem a coluna (a consulta de listagem tem uma extra). */
    private boolean temColuna(ResultSet resultado, String nome) throws SQLException {
        var metadados = resultado.getMetaData();
        for (int i = 1; i <= metadados.getColumnCount(); i++) {
            if (nome.equalsIgnoreCase(metadados.getColumnLabel(i))) {
                return true;
            }
        }
        return false;
    }
}
