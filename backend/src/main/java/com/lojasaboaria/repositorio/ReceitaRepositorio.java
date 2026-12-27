package com.lojasaboaria.repositorio;

import com.lojasaboaria.modelo.ItemReceita;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositório das receitas (tabela "receitas"): quais matérias-primas e quanto de cada
 * entram em uma unidade de cada sabonete.
 */
public class ReceitaRepositorio {

    /** Receita de um sabonete, com o nome e a unidade de cada matéria-prima. */
    public List<ItemReceita> listarPorProduto(Connection conexao, long produtoId) throws SQLException {
        String sql = "SELECT r.materialId, m.nome AS materialNome, m.unidade, r.quantidade "
                + "FROM receitas r JOIN materiais m ON m.id = r.materialId "
                + "WHERE r.produtoId = ? ORDER BY m.nome";
        List<ItemReceita> itens = new ArrayList<>();
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setLong(1, produtoId);
            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    ItemReceita item = new ItemReceita();
                    item.setMaterialId(resultado.getLong("materialId"));
                    item.setMaterialNome(resultado.getString("materialNome"));
                    item.setUnidade(resultado.getString("unidade"));
                    item.setQuantidade(resultado.getInt("quantidade"));
                    itens.add(item);
                }
            }
        }
        return itens;
    }

    /** Troca a receita inteira: apaga a antiga e grava a nova. Quem chama abre a transação. */
    public void substituir(Connection conexao, long produtoId, List<ItemReceita> itens) throws SQLException {
        try (PreparedStatement apagar = conexao.prepareStatement("DELETE FROM receitas WHERE produtoId = ?")) {
            apagar.setLong(1, produtoId);
            apagar.executeUpdate();
        }
        if (itens.isEmpty()) {
            return;
        }
        try (PreparedStatement inserir = conexao.prepareStatement(
                "INSERT INTO receitas (produtoId, materialId, quantidade) VALUES (?, ?, ?)")) {
            for (ItemReceita item : itens) {
                inserir.setLong(1, produtoId);
                inserir.setLong(2, item.getMaterialId());
                inserir.setInt(3, item.getQuantidade());
                inserir.addBatch();
            }
            inserir.executeBatch();
        }
    }
}
