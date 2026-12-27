package com.lojasaboaria.repositorio;

import com.lojasaboaria.modelo.ImagemProduto;
import com.lojasaboaria.modelo.ItemCatalogo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repositório das fotos (tabela "produto_imagens") e da consulta do catálogo.
 */
public class ImagemRepositorio {

    /** Grava (ou troca) a foto do produto. Quem chama abre a transação. */
    public void salvar(Connection conexao, long produtoId, String tipo, byte[] conteudo) throws SQLException {
        apagar(conexao, produtoId);
        String sql = "INSERT INTO produto_imagens (produtoId, tipo, conteudo, atualizadoEm) VALUES (?, ?, ?, SYSDATETIME())";
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setLong(1, produtoId);
            comando.setString(2, tipo);
            comando.setBytes(3, conteudo); // VARBINARY(MAX): os bytes vão direto, sem converter para texto
            comando.executeUpdate();
        }
    }

    public Optional<ImagemProduto> buscar(Connection conexao, long produtoId) throws SQLException {
        try (PreparedStatement comando = conexao.prepareStatement(
                "SELECT tipo, conteudo FROM produto_imagens WHERE produtoId = ?")) {
            comando.setLong(1, produtoId);
            try (ResultSet resultado = comando.executeQuery()) {
                if (!resultado.next()) {
                    return Optional.empty();
                }
                return Optional.of(new ImagemProduto(resultado.getString("tipo"), resultado.getBytes("conteudo")));
            }
        }
    }

    /** Apaga a foto e devolve quantas linhas saíram (0 se não havia foto). */
    public int apagar(Connection conexao, long produtoId) throws SQLException {
        try (PreparedStatement comando = conexao.prepareStatement("DELETE FROM produto_imagens WHERE produtoId = ?")) {
            comando.setLong(1, produtoId);
            return comando.executeUpdate();
        }
    }

    /**
     * Sabonetes ativos como o cliente vê. O LEFT JOIN traz também quem não tem foto
     * (temFoto = 0). Os bytes da foto NÃO vêm aqui: a tela busca cada foto pela rota própria,
     * usando fotoVersao no endereço para nunca mostrar uma foto antiga guardada pelo navegador.
     */
    public List<ItemCatalogo> listarCatalogo(Connection conexao) throws SQLException {
        String sql = "SELECT p.id, p.nome, p.descricao, p.essencia, p.precoVenda, p.quantidadeEstoque, "
                + "CASE WHEN i.produtoId IS NULL THEN 0 ELSE 1 END AS temFoto, i.atualizadoEm "
                + "FROM produtos p LEFT JOIN produto_imagens i ON i.produtoId = p.id "
                + "WHERE p.ativo = 1 ORDER BY p.nome";
        List<ItemCatalogo> itens = new ArrayList<>();
        try (PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                ItemCatalogo item = new ItemCatalogo();
                item.setId(resultado.getLong("id"));
                item.setNome(resultado.getString("nome"));
                item.setDescricao(resultado.getString("descricao"));
                item.setEssencia(resultado.getString("essencia"));
                item.setPrecoVenda(resultado.getBigDecimal("precoVenda"));
                item.setDisponivel(resultado.getInt("quantidadeEstoque") > 0);
                item.setTemFoto(resultado.getInt("temFoto") == 1);
                // A data em que a foto foi salva serve de "versão" da foto (null se não tem foto).
                java.sql.Timestamp atualizadoEm = resultado.getTimestamp("atualizadoEm");
                item.setFotoVersao(atualizadoEm == null ? null : atualizadoEm.getTime());
                itens.add(item);
            }
        }
        return itens;
    }
}
