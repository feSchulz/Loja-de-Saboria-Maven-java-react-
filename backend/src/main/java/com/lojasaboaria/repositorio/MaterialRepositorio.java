package com.lojasaboaria.repositorio;

import com.lojasaboaria.modelo.Material;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repositório das matérias-primas (tabela "materiais"). Todo o SQL dela fica aqui.
 */
public class MaterialRepositorio {

    private static final String COLUNAS = "id, nome, unidade, quantidadeEstoque, estoqueMinimo, ativo";

    /** Lista as matérias-primas. Por padrão só as ativas, em ordem alfabética. */
    public List<Material> listar(Connection conexao, boolean incluirInativos) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM materiais "
                + (incluirInativos ? "" : "WHERE ativo = 1 ")
                + "ORDER BY nome";
        List<Material> lista = new ArrayList<>();
        try (PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                lista.add(mapear(resultado));
            }
        }
        return lista;
    }

    public Optional<Material> buscarPorId(Connection conexao, long id) throws SQLException {
        return buscar(conexao, id, "");
    }

    /** Busca TRAVANDO a linha (UPDLOCK), para que duas produções não gastem o mesmo estoque ao mesmo tempo. */
    public Optional<Material> buscarPorIdComTrava(Connection conexao, long id) throws SQLException {
        return buscar(conexao, id, " WITH (UPDLOCK, ROWLOCK)");
    }

    private Optional<Material> buscar(Connection conexao, long id, String dica) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM materiais" + dica + " WHERE id = ?";
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setLong(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next() ? Optional.of(mapear(resultado)) : Optional.empty();
            }
        }
    }

    public long inserir(Connection conexao, Material material) throws SQLException {
        String sql = "INSERT INTO materiais (nome, unidade, quantidadeEstoque, estoqueMinimo, ativo) VALUES (?, ?, ?, ?, 1)";
        try (PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comando.setString(1, material.getNome());
            comando.setString(2, material.getUnidade());
            comando.setInt(3, material.getQuantidadeEstoque());
            comando.setInt(4, material.getEstoqueMinimo());
            comando.executeUpdate();
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                chaves.next();
                return chaves.getLong(1);
            }
        }
    }

    /** Soma (delta positivo) ou subtrai (delta negativo), feito no próprio banco. */
    public void alterarEstoque(Connection conexao, long id, int delta) throws SQLException {
        try (PreparedStatement comando = conexao.prepareStatement(
                "UPDATE materiais SET quantidadeEstoque = quantidadeEstoque + ? WHERE id = ?")) {
            comando.setInt(1, delta);
            comando.setLong(2, id);
            comando.executeUpdate();
        }
    }

    private Material mapear(ResultSet resultado) throws SQLException {
        Material material = new Material();
        material.setId(resultado.getLong("id"));
        material.setNome(resultado.getString("nome"));
        material.setUnidade(resultado.getString("unidade"));
        material.setQuantidadeEstoque(resultado.getInt("quantidadeEstoque"));
        material.setEstoqueMinimo(resultado.getInt("estoqueMinimo"));
        material.setAtivo(resultado.getBoolean("ativo"));
        return material;
    }
}
