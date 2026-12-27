package com.lojasaboaria.repositorio;

import com.lojasaboaria.modelo.MovimentacaoEstoque;
import com.lojasaboaria.modelo.TipoMovimentacao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositório do histórico de estoque (tabela "movimentacoes_estoque").
 * Só grava e lê. Quem decide QUANDO gravar é o ControleEstoque.
 */
public class MovimentacaoRepositorio {

    /** Grava uma movimentação e devolve o id gerado. */
    public long inserir(Connection conexao, MovimentacaoEstoque movimentacao) throws SQLException {
        String sql = "INSERT INTO movimentacoes_estoque "
                + "(produtoId, tipo, variacao, saldoApos, motivo, pedidoId, dataHora) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comando.setLong(1, movimentacao.getProdutoId());
            comando.setString(2, movimentacao.getTipo().name());
            comando.setInt(3, movimentacao.getVariacao());
            comando.setInt(4, movimentacao.getSaldoApos());
            comando.setString(5, movimentacao.getMotivo());
            if (movimentacao.getPedidoId() == null) {
                comando.setNull(6, Types.INTEGER);
            } else {
                comando.setLong(6, movimentacao.getPedidoId());
            }
            comando.setTimestamp(7, Timestamp.valueOf(movimentacao.getDataHora()));
            comando.executeUpdate();
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                chaves.next();
                return chaves.getLong(1);
            }
        }
    }

    /**
     * Lista o histórico, do mais recente para o mais antigo.
     * Filtros opcionais: produto e tipo. "? IS NULL OR ..." faz o filtro ser ignorado quando o valor é null.
     */
    public List<MovimentacaoEstoque> listar(Connection conexao, Long produtoId, TipoMovimentacao tipo, int limite)
            throws SQLException {
        String sql = "SELECT TOP (?) m.id, m.produtoId, p.nome AS produtoNome, m.tipo, m.variacao, "
                + "m.saldoApos, m.motivo, m.pedidoId, m.dataHora "
                + "FROM movimentacoes_estoque m "
                + "JOIN produtos p ON p.id = m.produtoId "
                + "WHERE (? IS NULL OR m.produtoId = ?) AND (? IS NULL OR m.tipo = ?) "
                + "ORDER BY m.dataHora DESC, m.id DESC";
        List<MovimentacaoEstoque> lista = new ArrayList<>();
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, limite);
            if (produtoId == null) {
                comando.setNull(2, Types.INTEGER);
                comando.setNull(3, Types.INTEGER);
            } else {
                comando.setLong(2, produtoId);
                comando.setLong(3, produtoId);
            }
            if (tipo == null) {
                comando.setNull(4, Types.NVARCHAR);
                comando.setNull(5, Types.NVARCHAR);
            } else {
                comando.setString(4, tipo.name());
                comando.setString(5, tipo.name());
            }
            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    lista.add(mapear(resultado));
                }
            }
        }
        return lista;
    }

    private MovimentacaoEstoque mapear(ResultSet resultado) throws SQLException {
        MovimentacaoEstoque mov = new MovimentacaoEstoque();
        mov.setId(resultado.getLong("id"));
        mov.setProdutoId(resultado.getLong("produtoId"));
        mov.setProdutoNome(resultado.getString("produtoNome"));
        mov.setTipo(TipoMovimentacao.valueOf(resultado.getString("tipo")));
        mov.setVariacao(resultado.getInt("variacao"));
        mov.setSaldoApos(resultado.getInt("saldoApos"));
        mov.setMotivo(resultado.getString("motivo"));
        long pedido = resultado.getLong("pedidoId");
        mov.setPedidoId(resultado.wasNull() ? null : pedido);
        mov.setDataHora(resultado.getTimestamp("dataHora").toLocalDateTime());
        return mov;
    }
}
