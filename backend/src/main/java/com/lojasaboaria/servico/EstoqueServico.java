package com.lojasaboaria.servico;

import com.lojasaboaria.config.Transacao;
import com.lojasaboaria.erro.ErroAplicacao;
import com.lojasaboaria.modelo.MovimentacaoEstoque;
import com.lojasaboaria.modelo.NovaMovimentacao;
import com.lojasaboaria.modelo.Produto;
import com.lojasaboaria.modelo.ResumoEstoque;
import com.lojasaboaria.modelo.TipoMovimentacao;
import com.lojasaboaria.repositorio.MovimentacaoRepositorio;
import com.lojasaboaria.repositorio.ProdutoRepositorio;
import com.lojasaboaria.util.Validacao;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Regras da tela de controle de estoque: lançar entradas, saídas e ajustes,
 * consultar o histórico e os números gerais.
 *
 * As vendas e os cancelamentos NÃO passam por aqui: eles são lançados pelo PedidoServico,
 * mas também usam o ControleEstoque.
 */
public class EstoqueServico {

    /** Quantas movimentações o histórico devolve de uma vez. */
    private static final int LIMITE_HISTORICO = 200;

    private final DataSource dataSource;
    private final ProdutoRepositorio produtos;
    private final MovimentacaoRepositorio movimentacoes;
    private final ControleEstoque controle;

    public EstoqueServico(DataSource dataSource, ProdutoRepositorio produtos,
                          MovimentacaoRepositorio movimentacoes, ControleEstoque controle) {
        this.dataSource = dataSource;
        this.produtos = produtos;
        this.movimentacoes = movimentacoes;
        this.controle = controle;
    }

    /**
     * Lança uma movimentação manual (ENTRADA, SAIDA ou AJUSTE).
     * Confere as regras, calcula a variação e aplica tudo numa transação.
     */
    public MovimentacaoEstoque movimentar(NovaMovimentacao dados) throws SQLException {
        TipoMovimentacao tipo = tipoDe(dados.getTipo());
        if (!tipo.ehManual()) {
            throw new ErroAplicacao(400, "Devolução é gerada automaticamente quando um pedido é cancelado.");
        }
        String motivo = Validacao.textoOpcional(dados.getMotivo(), "motivo", 200);
        if (tipo == TipoMovimentacao.AJUSTE && motivo == null) {
            throw new ErroAplicacao(400, "Informe o motivo do ajuste (ex.: contagem mensal, quebra).");
        }

        return Transacao.executar(dataSource, conexao -> {
            Produto produto = produtos.buscarPorIdComTrava(conexao, dados.getProdutoId())
                    .orElseThrow(() -> new ErroAplicacao(404, "Produto não encontrado."));
            if (!produto.isAtivo()) {
                throw new ErroAplicacao(400, "O produto '" + produto.getNome() + "' está inativo.");
            }

            int variacao = calcularVariacao(tipo, produto.getQuantidadeEstoque(), dados.getQuantidade());
            return controle.aplicar(conexao, produto, tipo, variacao, null, motivo);
        });
    }

    /** Histórico, com filtros opcionais por produto e por tipo. */
    public List<MovimentacaoEstoque> listarMovimentacoes(Long produtoId, TipoMovimentacao tipo) throws SQLException {
        return Transacao.executar(dataSource,
                conexao -> movimentacoes.listar(conexao, produtoId, tipo, LIMITE_HISTORICO));
    }

    /** Números do topo da tela, calculados sobre os produtos ativos. */
    public ResumoEstoque resumo() throws SQLException {
        return Transacao.executar(dataSource, conexao -> {
            List<Produto> ativos = produtos.listar(conexao, false);

            ResumoEstoque resumo = new ResumoEstoque();
            BigDecimal valor = BigDecimal.ZERO;
            int unidades = 0;
            int baixo = 0;
            int zerados = 0;
            for (Produto produto : ativos) {
                int quantidade = produto.getQuantidadeEstoque();
                unidades += quantidade;
                valor = valor.add(produto.getPrecoVenda().multiply(BigDecimal.valueOf(quantidade)));
                if (quantidade == 0) {
                    zerados++;
                } else if (quantidade <= produto.getEstoqueMinimo()) {
                    baixo++;
                }
            }
            resumo.setProdutosAtivos(ativos.size());
            resumo.setUnidadesEmEstoque(unidades);
            resumo.setValorEmEstoque(valor);
            resumo.setProdutosComEstoqueBaixo(baixo);
            resumo.setProdutosZerados(zerados);
            return resumo;
        });
    }

    /**
     * Calcula a variação que a operação causa no estoque. Método "puro" (sem banco),
     * por isso é fácil de testar. Lança ErroAplicacao se a operação não puder acontecer.
     *
     *   ENTRADA: soma a quantidade.
     *   SAIDA:   subtrai, mas não deixa o estoque ficar negativo (409).
     *   AJUSTE:  a quantidade é a contagem; a variação é a diferença para o estoque atual.
     */
    static int calcularVariacao(TipoMovimentacao tipo, int estoqueAtual, int quantidade) {
        return switch (tipo) {
            case ENTRADA -> Validacao.inteiroPositivo(quantidade, "quantidade");
            case SAIDA -> {
                int saida = Validacao.inteiroPositivo(quantidade, "quantidade");
                if (saida > estoqueAtual) {
                    throw new ErroAplicacao(409, "Estoque insuficiente: há " + estoqueAtual
                            + " unidade(s), a saída pedida é de " + saida + ".");
                }
                yield -saida;
            }
            case AJUSTE -> {
                int contagem = Validacao.inteiroNaoNegativo(quantidade, "contagem");
                int diferenca = contagem - estoqueAtual;
                if (diferenca == 0) {
                    throw new ErroAplicacao(400, "A contagem é igual ao estoque atual. Nada a ajustar.");
                }
                yield diferenca;
            }
            case DEVOLUCAO -> throw new ErroAplicacao(400, "Devolução é gerada pelo cancelamento de pedido.");
        };
    }

    /** Converte o texto do JSON em TipoMovimentacao, com erro claro se for inválido. */
    public static TipoMovimentacao tipoDe(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new ErroAplicacao(400, "Informe o tipo: ENTRADA, SAIDA, AJUSTE ou DEVOLUCAO.");
        }
        try {
            return TipoMovimentacao.valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException erro) {
            throw new ErroAplicacao(400, "Tipo inválido. Use ENTRADA, SAIDA, AJUSTE ou DEVOLUCAO.");
        }
    }
}
