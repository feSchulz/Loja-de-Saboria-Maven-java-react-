package com.lojasaboaria.repositorio;

import com.lojasaboaria.modelo.Produto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repositório de produtos: TODO o SQL da tabela "produtos" mora aqui.
 *
 * Repositório = a única classe que conversa com o banco para um assunto.
 * Os serviços chamam estes métodos e nunca escrevem SQL.
 *
 * Os métodos recebem a Connection de fora. Quem decide a transação é o serviço
 * (via Transacao.executar). O repositório só executa o que lhe pedem.
 *
 * SEGURANÇA: sempre usamos PreparedStatement com "?" (parâmetros). Nunca concatenamos
 * texto do usuário dentro do SQL: isso evita SQL Injection.
 */
public class ProdutoRepositorio {

    /** Lista de colunas reutilizada nas consultas (evita repetir e errar a grafia). */
    private static final String COLUNAS =
            "id, nome, descricao, essencia, precoVenda, quantidadeEstoque, estoqueMinimo, ativo";

    /** Lista os produtos. Por padrão só os ativos, em ordem alfabética. */
    public List<Produto> listar(Connection conexao, boolean incluirInativos) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM produtos "
                + (incluirInativos ? "" : "WHERE ativo = 1 ")
                + "ORDER BY nome";
        List<Produto> lista = new ArrayList<>();
        try (PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                lista.add(mapear(resultado));
            }
        }
        return lista;
    }

    /** Busca um produto pelo id. Optional = "pode vir vazio", evita devolver null. */
    public Optional<Produto> buscarPorId(Connection conexao, long id) throws SQLException {
        return buscar(conexao, id, "");
    }

    /**
     * Busca o produto TRAVANDO a linha (UPDLOCK). Outra transação que tentar travar
     * o mesmo produto espera até esta terminar. Isso impede dois pedidos de venderem
     * o último sabonete ao mesmo tempo (condição de corrida).
     */
    public Optional<Produto> buscarPorIdComTrava(Connection conexao, long id) throws SQLException {
        return buscar(conexao, id, " WITH (UPDLOCK, ROWLOCK)");
    }

    private Optional<Produto> buscar(Connection conexao, long id, String dica) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM produtos" + dica + " WHERE id = ?";
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setLong(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next() ? Optional.of(mapear(resultado)) : Optional.empty();
            }
        }
    }

    /**
     * Insere um produto e devolve o id gerado pelo banco (coluna IDENTITY).
     * RETURN_GENERATED_KEYS pede ao driver que devolva esse id.
     */
    public long inserir(Connection conexao, Produto produto) throws SQLException {
        String sql = "INSERT INTO produtos (nome, descricao, essencia, precoVenda, quantidadeEstoque, estoqueMinimo, ativo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comando.setString(1, produto.getNome());
            comando.setString(2, produto.getDescricao());
            comando.setString(3, produto.getEssencia());
            comando.setBigDecimal(4, produto.getPrecoVenda());
            comando.setInt(5, produto.getQuantidadeEstoque());
            comando.setInt(6, produto.getEstoqueMinimo());
            comando.setBoolean(7, true);
            comando.executeUpdate();
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                chaves.next();
                return chaves.getLong(1);
            }
        }
    }

    /**
     * Atualiza os dados editáveis. O estoque NÃO entra aqui: ele só muda por
     * entrada de estoque ou por pedido, para não ser sobrescrito sem querer.
     */
    public void atualizar(Connection conexao, Produto produto) throws SQLException {
        String sql = "UPDATE produtos SET nome = ?, descricao = ?, essencia = ?, precoVenda = ?, estoqueMinimo = ? "
                + "WHERE id = ?";
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, produto.getNome());
            comando.setString(2, produto.getDescricao());
            comando.setString(3, produto.getEssencia());
            comando.setBigDecimal(4, produto.getPrecoVenda());
            comando.setInt(5, produto.getEstoqueMinimo());
            comando.setLong(6, produto.getId());
            comando.executeUpdate();
        }
    }

    /**
     * Soma (delta positivo) ou subtrai (delta negativo) do estoque.
     * Fazemos a conta no próprio banco ("quantidadeEstoque + ?") em vez de ler, somar
     * no Java e gravar. Assim o cálculo acontece em um único comando, sem perder atualizações.
     */
    public void alterarEstoque(Connection conexao, long id, int delta) throws SQLException {
        String sql = "UPDATE produtos SET quantidadeEstoque = quantidadeEstoque + ? WHERE id = ?";
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, delta);
            comando.setLong(2, id);
            comando.executeUpdate();
        }
    }

    /** "Exclusão" lógica: marca como inativo. O histórico de pedidos continua válido. */
    public void desativar(Connection conexao, long id) throws SQLException {
        try (PreparedStatement comando = conexao.prepareStatement("UPDATE produtos SET ativo = 0 WHERE id = ?")) {
            comando.setLong(1, id);
            comando.executeUpdate();
        }
    }

    /** Quantos produtos ativos estão com estoque igual ou abaixo do mínimo. */
    public int contarEstoqueBaixo(Connection conexao) throws SQLException {
        String sql = "SELECT COUNT(*) FROM produtos WHERE ativo = 1 AND quantidadeEstoque <= estoqueMinimo";
        try (PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {
            resultado.next();
            return resultado.getInt(1);
        }
    }

    /**
     * Converte UMA linha do ResultSet em um objeto Produto.
     * Os nomes das colunas batem com os do SQL acima (getLong("id"), getString("nome")...).
     */
    private Produto mapear(ResultSet resultado) throws SQLException {
        Produto produto = new Produto();
        produto.setId(resultado.getLong("id"));
        produto.setNome(resultado.getString("nome"));
        produto.setDescricao(resultado.getString("descricao"));
        produto.setEssencia(resultado.getString("essencia"));
        produto.setPrecoVenda(resultado.getBigDecimal("precoVenda"));
        produto.setQuantidadeEstoque(resultado.getInt("quantidadeEstoque"));
        produto.setEstoqueMinimo(resultado.getInt("estoqueMinimo"));
        produto.setAtivo(resultado.getBoolean("ativo"));
        return produto;
    }
}
