package com.lojasaboaria.config;

import com.lojasaboaria.repositorio.ImagemRepositorio;
import com.lojasaboaria.repositorio.MaterialRepositorio;
import com.lojasaboaria.repositorio.MovimentacaoMaterialRepositorio;
import com.lojasaboaria.repositorio.MovimentacaoRepositorio;
import com.lojasaboaria.repositorio.PedidoRepositorio;
import com.lojasaboaria.repositorio.ProdutoRepositorio;
import com.lojasaboaria.repositorio.ReceitaRepositorio;
import com.lojasaboaria.servico.CatalogoServico;
import com.lojasaboaria.servico.ControleEstoque;
import com.lojasaboaria.servico.ControleMateriais;
import com.lojasaboaria.servico.EstoqueServico;
import com.lojasaboaria.servico.MaterialServico;
import com.lojasaboaria.servico.PedidoServico;
import com.lojasaboaria.servico.ProducaoServico;
import com.lojasaboaria.servico.ProdutoServico;
import com.lojasaboaria.servico.ReceitaServico;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/**
 * "Montagem" da aplicação: cria e guarda os objetos compartilhados
 * (o pool de conexões e os serviços).
 *
 * Por que aqui e não nos recursos REST? Para que cada recurso não precise saber como
 * as peças são construídas. Os recursos só pedem: Aplicacao.pedidoServico().
 *
 * O DataSource vem do Tomcat via JNDI (nome "jdbc/LojaSaboaria", em META-INF/context.xml).
 */
public final class Aplicacao {

    /** Nome JNDI: caminho do recurso dentro do "diretório" do Tomcat. */
    private static final String NOME_JNDI = "java:comp/env/jdbc/LojaSaboaria";

    private static DataSource dataSource;
    private static ProdutoServico produtoServico;
    private static PedidoServico pedidoServico;
    private static EstoqueServico estoqueServico;
    private static ControleEstoque controleEstoque;
    private static ControleMateriais controleMateriais;
    private static MaterialServico materialServico;
    private static ReceitaServico receitaServico;
    private static ProducaoServico producaoServico;
    private static CatalogoServico catalogoServico;

    private Aplicacao() {
    }

    /**
     * "synchronized": só uma thread por vez entra aqui. Como vários usuários acessam
     * a API ao mesmo tempo, isso evita criar dois objetos por engano.
     */
    public static synchronized DataSource dataSource() {
        if (dataSource == null) {
            try {
                dataSource = (DataSource) new InitialContext().lookup(NOME_JNDI);
            } catch (NamingException erro) {
                throw new IllegalStateException("DataSource '" + NOME_JNDI + "' não encontrado. Confira META-INF/context.xml.", erro);
            }
        }
        return dataSource;
    }

    /** O único "dono" da mudança de saldo dos produtos prontos. */
    public static synchronized ControleEstoque controleEstoque() {
        if (controleEstoque == null) {
            controleEstoque = new ControleEstoque(new ProdutoRepositorio(), new MovimentacaoRepositorio());
        }
        return controleEstoque;
    }

    /** O único "dono" da mudança de saldo das matérias-primas. */
    public static synchronized ControleMateriais controleMateriais() {
        if (controleMateriais == null) {
            controleMateriais = new ControleMateriais(new MaterialRepositorio(), new MovimentacaoMaterialRepositorio());
        }
        return controleMateriais;
    }

    public static synchronized ProdutoServico produtoServico() {
        if (produtoServico == null) {
            produtoServico = new ProdutoServico(dataSource(), new ProdutoRepositorio(), controleEstoque());
        }
        return produtoServico;
    }

    public static synchronized PedidoServico pedidoServico() {
        if (pedidoServico == null) {
            pedidoServico = new PedidoServico(dataSource(), new PedidoRepositorio(), new ProdutoRepositorio(), controleEstoque());
        }
        return pedidoServico;
    }

    public static synchronized EstoqueServico estoqueServico() {
        if (estoqueServico == null) {
            estoqueServico = new EstoqueServico(dataSource(), new ProdutoRepositorio(),
                    new MovimentacaoRepositorio(), controleEstoque());
        }
        return estoqueServico;
    }

    public static synchronized MaterialServico materialServico() {
        if (materialServico == null) {
            materialServico = new MaterialServico(dataSource(), new MaterialRepositorio(),
                    new MovimentacaoMaterialRepositorio(), controleMateriais());
        }
        return materialServico;
    }

    public static synchronized ReceitaServico receitaServico() {
        if (receitaServico == null) {
            receitaServico = new ReceitaServico(dataSource(), new ProdutoRepositorio(),
                    new MaterialRepositorio(), new ReceitaRepositorio());
        }
        return receitaServico;
    }

    public static synchronized CatalogoServico catalogoServico() {
        if (catalogoServico == null) {
            catalogoServico = new CatalogoServico(dataSource(), new ProdutoRepositorio(), new ImagemRepositorio());
        }
        return catalogoServico;
    }

    public static synchronized ProducaoServico producaoServico() {
        if (producaoServico == null) {
            producaoServico = new ProducaoServico(dataSource(), new ProdutoRepositorio(), new MaterialRepositorio(),
                    new ReceitaRepositorio(), controleEstoque(), controleMateriais());
        }
        return producaoServico;
    }
}
