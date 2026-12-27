package com.lojasaboaria.servico;

import com.lojasaboaria.config.Transacao;
import com.lojasaboaria.erro.ErroAplicacao;
import com.lojasaboaria.modelo.Produto;
import com.lojasaboaria.modelo.TipoMovimentacao;
import com.lojasaboaria.repositorio.ProdutoRepositorio;
import com.lojasaboaria.util.Validacao;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Regras de negócio do cadastro de produtos (sabonetes).
 *
 * As mudanças de ESTOQUE não ficam aqui: a entrada e a saída são feitas pelo
 * EstoqueServico, que registra o histórico.
 */
public class ProdutoServico {

    private final DataSource dataSource;
    private final ProdutoRepositorio produtos;
    private final ControleEstoque controle;

    /**
     * Injeção de dependências pelo construtor: quem cria o serviço entrega as peças prontas.
     */
    public ProdutoServico(DataSource dataSource, ProdutoRepositorio produtos, ControleEstoque controle) {
        this.dataSource = dataSource;
        this.produtos = produtos;
        this.controle = controle;
    }

    public List<Produto> listar(boolean incluirInativos) throws SQLException {
        return Transacao.executar(dataSource, conexao -> produtos.listar(conexao, incluirInativos));
    }

    /** Busca um produto ou lança 404 se não existir. */
    public Produto buscar(long id) throws SQLException {
        return Transacao.executar(dataSource, conexao -> buscarOuFalhar(conexao, id));
    }

    /**
     * Cria um sabonete novo. O estoque inicial informado no cadastro vira uma ENTRADA
     * no histórico, para que todo o saldo tenha origem registrada.
     */
    public Produto criar(Produto dados) throws SQLException {
        validar(dados);
        int estoqueInicial = Validacao.inteiroNaoNegativo(dados.getQuantidadeEstoque(), "quantidadeEstoque");
        return Transacao.executar(dataSource, conexao -> {
            // Insere zerado e lança a entrada pelo ControleEstoque: assim o saldo
            // é somado uma única vez e o histórico registra a origem.
            dados.setQuantidadeEstoque(0);
            long id = produtos.inserir(conexao, dados);
            if (estoqueInicial > 0) {
                Produto recemCriado = buscarOuFalhar(conexao, id);
                controle.aplicar(conexao, recemCriado, TipoMovimentacao.ENTRADA,
                        estoqueInicial, null, "Estoque inicial no cadastro");
            }
            return buscarOuFalhar(conexao, id);
        });
    }

    /** Altera nome, preço, descrição, essência e estoque mínimo. O estoque atual não muda aqui. */
    public Produto atualizar(long id, Produto dados) throws SQLException {
        validar(dados);
        return Transacao.executar(dataSource, conexao -> {
            Produto existente = buscarOuFalhar(conexao, id);
            dados.setId(id);
            dados.setAtivo(existente.isAtivo());
            produtos.atualizar(conexao, dados);
            return buscarOuFalhar(conexao, id);
        });
    }

    /** "Remove" o produto da loja (marca como inativo). Os pedidos antigos continuam íntegros. */
    public void desativar(long id) throws SQLException {
        Transacao.executar(dataSource, conexao -> {
            buscarOuFalhar(conexao, id);
            produtos.desativar(conexao, id);
            return null;
        });
    }

    /** Busca dentro de uma transação já aberta. Lança 404 se não achar. */
    private Produto buscarOuFalhar(Connection conexao, long id) throws SQLException {
        return produtos.buscarPorId(conexao, id)
                .orElseThrow(() -> new ErroAplicacao(404, "Produto não encontrado."));
    }

    /** Valida os campos que o usuário pode preencher. Normaliza o que é válido. */
    private static void validar(Produto produto) {
        produto.setNome(Validacao.textoObrigatorio(produto.getNome(), "nome", 120));
        produto.setDescricao(Validacao.textoOpcional(produto.getDescricao(), "descricao", 500));
        produto.setEssencia(Validacao.textoOpcional(produto.getEssencia(), "essencia", 80));
        produto.setPrecoVenda(Validacao.valorPositivo(produto.getPrecoVenda(), "precoVenda"));
        produto.setEstoqueMinimo(Validacao.inteiroNaoNegativo(produto.getEstoqueMinimo(), "estoqueMinimo"));
    }
}
