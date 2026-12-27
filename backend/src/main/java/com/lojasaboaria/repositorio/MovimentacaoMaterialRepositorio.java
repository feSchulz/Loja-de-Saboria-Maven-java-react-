package com.lojasaboaria.repositorio;

import com.lojasaboaria.modelo.MovimentacaoMaterial;
import com.lojasaboaria.modelo.TipoMovimentacaoMaterial;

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
 * Repositório do histórico de matérias-primas (tabela "movimentacoes_materiais").
 */
public class MovimentacaoMaterialRepositorio {

    public long inserir(Connection conexao, MovimentacaoMaterial movimentacao) throws SQLException {
        String sql = "INSERT INTO movimentacoes_materiais "
                + "(materialId, tipo, variacao, saldoApos, motivo, produtoId, dataHora) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comando.setLong(1, movimentacao.getMaterialId());
            comando.setString(2, movimentacao.getTipo().name());
            comando.setInt(3, movimentacao.getVariacao());
            comando.setInt(4, movimentacao.getSaldoApos());
            comando.setString(5, movimentacao.getMotivo());
            if (movimentacao.getProdutoId() == null) {
                comando.setNull(6, Types.INTEGER);
            } else {
                comando.setLong(6, movimentacao.getProdutoId());
            }
            comando.setTimestamp(7, Timestamp.valueOf(movimentacao.getDataHora()));
            comando.executeUpdate();
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                chaves.next();
                return chaves.getLong(1);
            }
        }
    }

    /** Histórico, do mais recente para o mais antigo. Filtro por matéria-prima é opcional. */
    public List<MovimentacaoMaterial> listar(Connection conexao, Long materialId, int limite) throws SQLException {
        String sql = "SELECT TOP (?) mv.id, mv.materialId, m.nome AS materialNome, m.unidade, mv.tipo, "
                + "mv.variacao, mv.saldoApos, mv.motivo, mv.produtoId, mv.dataHora "
                + "FROM movimentacoes_materiais mv JOIN materiais m ON m.id = mv.materialId "
                + "WHERE (? IS NULL OR mv.materialId = ?) "
                + "ORDER BY mv.dataHora DESC, mv.id DESC";
        List<MovimentacaoMaterial> lista = new ArrayList<>();
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, limite);
            if (materialId == null) {
                comando.setNull(2, Types.INTEGER);
                comando.setNull(3, Types.INTEGER);
            } else {
                comando.setLong(2, materialId);
                comando.setLong(3, materialId);
            }
            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    lista.add(mapear(resultado));
                }
            }
        }
        return lista;
    }

    private MovimentacaoMaterial mapear(ResultSet resultado) throws SQLException {
        MovimentacaoMaterial mov = new MovimentacaoMaterial();
        mov.setId(resultado.getLong("id"));
        mov.setMaterialId(resultado.getLong("materialId"));
        mov.setMaterialNome(resultado.getString("materialNome"));
        mov.setUnidade(resultado.getString("unidade"));
        mov.setTipo(TipoMovimentacaoMaterial.valueOf(resultado.getString("tipo")));
        mov.setVariacao(resultado.getInt("variacao"));
        mov.setSaldoApos(resultado.getInt("saldoApos"));
        mov.setMotivo(resultado.getString("motivo"));
        long produto = resultado.getLong("produtoId");
        mov.setProdutoId(resultado.wasNull() ? null : produto);
        mov.setDataHora(resultado.getTimestamp("dataHora").toLocalDateTime());
        return mov;
    }
}
