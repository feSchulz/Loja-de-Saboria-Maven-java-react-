package com.lojasaboaria.servico;

import com.lojasaboaria.config.Transacao;
import com.lojasaboaria.erro.ErroAplicacao;
import com.lojasaboaria.modelo.Material;
import com.lojasaboaria.modelo.MovimentacaoMaterial;
import com.lojasaboaria.modelo.NovaMovimentacaoMaterial;
import com.lojasaboaria.modelo.TipoMovimentacaoMaterial;
import com.lojasaboaria.repositorio.MaterialRepositorio;
import com.lojasaboaria.repositorio.MovimentacaoMaterialRepositorio;
import com.lojasaboaria.util.Validacao;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

/**
 * Regras das matérias-primas: cadastro, entrada, ajuste de contagem e histórico.
 * O consumo na produção fica no ProducaoServico.
 */
public class MaterialServico {

    /** Unidades aceitas. Quantidades são inteiras, na unidade escolhida. */
    private static final Set<String> UNIDADES = Set.of("g", "ml", "un");
    private static final int LIMITE_HISTORICO = 200;

    private final DataSource dataSource;
    private final MaterialRepositorio materiais;
    private final MovimentacaoMaterialRepositorio movimentacoes;
    private final ControleMateriais controle;

    public MaterialServico(DataSource dataSource, MaterialRepositorio materiais,
                           MovimentacaoMaterialRepositorio movimentacoes, ControleMateriais controle) {
        this.dataSource = dataSource;
        this.materiais = materiais;
        this.movimentacoes = movimentacoes;
        this.controle = controle;
    }

    public List<Material> listar(boolean incluirInativos) throws SQLException {
        return Transacao.executar(dataSource, conexao -> materiais.listar(conexao, incluirInativos));
    }

    /** Cadastra uma matéria-prima. O estoque inicial vira uma ENTRADA no histórico. */
    public Material criar(Material dados) throws SQLException {
        String nome = Validacao.textoObrigatorio(dados.getNome(), "nome", 120);
        String unidade = unidadeValida(dados.getUnidade());
        int estoqueInicial = Validacao.inteiroNaoNegativo(dados.getQuantidadeEstoque(), "quantidadeEstoque");
        int minimo = Validacao.inteiroNaoNegativo(dados.getEstoqueMinimo(), "estoqueMinimo");

        return Transacao.executar(dataSource, conexao -> {
            Material novo = new Material();
            novo.setNome(nome);
            novo.setUnidade(unidade);
            novo.setQuantidadeEstoque(0); // o saldo entra pela ENTRADA abaixo, para ficar no histórico
            novo.setEstoqueMinimo(minimo);
            long id = materiais.inserir(conexao, novo);
            if (estoqueInicial > 0) {
                Material recemCriado = buscarOuFalhar(conexao, id);
                controle.aplicar(conexao, recemCriado, TipoMovimentacaoMaterial.ENTRADA,
                        estoqueInicial, null, "Estoque inicial no cadastro");
            }
            return buscarOuFalhar(conexao, id);
        });
    }

    /** Lança uma ENTRADA (compra) ou um AJUSTE (contagem) de matéria-prima. */
    public MovimentacaoMaterial movimentar(long id, NovaMovimentacaoMaterial dados) throws SQLException {
        TipoMovimentacaoMaterial tipo = tipoDe(dados.getTipo());
        if (!tipo.ehManual()) {
            throw new ErroAplicacao(400, "Consumo é gerado pela produção de sabonetes.");
        }
        String motivo = Validacao.textoOpcional(dados.getMotivo(), "motivo", 200);
        if (tipo == TipoMovimentacaoMaterial.AJUSTE && motivo == null) {
            throw new ErroAplicacao(400, "Informe o motivo do ajuste (ex.: contagem mensal, quebra).");
        }

        return Transacao.executar(dataSource, conexao -> {
            Material material = materiais.buscarPorIdComTrava(conexao, id)
                    .orElseThrow(() -> new ErroAplicacao(404, "Matéria-prima não encontrada."));
            if (!material.isAtivo()) {
                throw new ErroAplicacao(400, "A matéria-prima '" + material.getNome() + "' está inativa.");
            }
            int variacao = variacaoDe(tipo, material.getQuantidadeEstoque(), dados.getQuantidade());
            return controle.aplicar(conexao, material, tipo, variacao, null, motivo);
        });
    }

    /** Histórico das matérias-primas, com filtro opcional por material. */
    public List<MovimentacaoMaterial> historico(Long materialId) throws SQLException {
        return Transacao.executar(dataSource, conexao -> movimentacoes.listar(conexao, materialId, LIMITE_HISTORICO));
    }

    /**
     * Calcula a variação de uma entrada ou de um ajuste. Método puro (sem banco), testável.
     *   ENTRADA: soma a quantidade.
     *   AJUSTE:  a quantidade é a contagem; a variação é a diferença para o saldo atual.
     */
    static int variacaoDe(TipoMovimentacaoMaterial tipo, int saldoAtual, int quantidade) {
        return switch (tipo) {
            case ENTRADA -> Validacao.inteiroPositivo(quantidade, "quantidade");
            case AJUSTE -> {
                int contagem = Validacao.inteiroNaoNegativo(quantidade, "contagem");
                int diferenca = contagem - saldoAtual;
                if (diferenca == 0) {
                    throw new ErroAplicacao(400, "A contagem é igual ao saldo atual. Nada a ajustar.");
                }
                yield diferenca;
            }
            case CONSUMO -> throw new ErroAplicacao(400, "Consumo é gerado pela produção de sabonetes.");
        };
    }

    /** Texto do JSON -> tipo. Aceita ENTRADA, AJUSTE e CONSUMO (este último é recusado depois). */
    static TipoMovimentacaoMaterial tipoDe(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new ErroAplicacao(400, "Informe o tipo: ENTRADA ou AJUSTE.");
        }
        try {
            return TipoMovimentacaoMaterial.valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException erro) {
            throw new ErroAplicacao(400, "Tipo inválido. Use ENTRADA ou AJUSTE.");
        }
    }

    /** Confere a unidade e devolve ela em minúsculas. */
    static String unidadeValida(String texto) {
        String unidade = Validacao.textoObrigatorio(texto, "unidade", 10).toLowerCase();
        if (!UNIDADES.contains(unidade)) {
            throw new ErroAplicacao(400, "A unidade deve ser g, ml ou un.");
        }
        return unidade;
    }

    private Material buscarOuFalhar(Connection conexao, long id) throws SQLException {
        return materiais.buscarPorId(conexao, id)
                .orElseThrow(() -> new ErroAplicacao(404, "Matéria-prima não encontrada."));
    }
}
