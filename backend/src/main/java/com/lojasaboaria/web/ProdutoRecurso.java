package com.lojasaboaria.web;

import com.lojasaboaria.config.Aplicacao;
import com.lojasaboaria.modelo.ItemReceita;
import com.lojasaboaria.modelo.NovaMovimentacao;
import com.lojasaboaria.modelo.Produto;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Rotas de produtos.
 *
 *   GET    /api/produtos               lista (use ?todos=true para incluir inativos)
 *   POST   /api/produtos               cria
 *   GET    /api/produtos/{id}          busca um
 *   PUT    /api/produtos/{id}          altera
 *   DELETE /api/produtos/{id}          desativa (exclusão lógica)
 *   GET    /api/produtos/{id}/receita  matérias-primas de UMA unidade do sabonete
 *   PUT    /api/produtos/{id}/receita  troca a receita inteira
 *   POST   /api/produtos/{id}/estoque  entrada de estoque  { "quantidade": 10 }
 *
 * Compare com o servlet antigo: lá era preciso quebrar a URL e testar o método com if/switch.
 * Aqui cada rota é um método, e o Jersey escolhe qual chamar pelas anotações.
 * O {id} da URL chega pronto como número em @PathParam("id") long id.
 */
@Path("/produtos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProdutoRecurso {

    /** Corpo do JSON de entrada de estoque. Campo público: o Gson preenche direto. */
    public static class EntradaEstoque {
        public int quantidade;
    }

    @GET
    public List<Produto> listar(@QueryParam("todos") boolean incluirInativos) throws SQLException {
        return Aplicacao.produtoServico().listar(incluirInativos);
    }

    @POST
    public Response criar(Produto dados) throws SQLException {
        Produto criado = Aplicacao.produtoServico().criar(dados);
        return Response.status(Response.Status.CREATED).entity(criado).build(); // 201 = criado
    }

    @GET
    @Path("/{id}")
    public Produto buscar(@PathParam("id") long id) throws SQLException {
        return Aplicacao.produtoServico().buscar(id);
    }

    @PUT
    @Path("/{id}")
    public Produto atualizar(@PathParam("id") long id, Produto dados) throws SQLException {
        return Aplicacao.produtoServico().atualizar(id, dados);
    }

    @DELETE
    @Path("/{id}")
    public Map<String, String> desativar(@PathParam("id") long id) throws SQLException {
        Aplicacao.produtoServico().desativar(id);
        return Map.of("mensagem", "Produto desativado.");
    }

    @GET
    @Path("/{id}/receita")
    public List<ItemReceita> receita(@PathParam("id") long id) throws SQLException {
        return Aplicacao.receitaServico().listar(id);
    }

    @PUT
    @Path("/{id}/receita")
    public List<ItemReceita> trocarReceita(@PathParam("id") long id, List<ItemReceita> itens) throws SQLException {
        return Aplicacao.receitaServico().substituir(id, itens);
    }

    /** Atalho para uma ENTRADA (a tela de estoque usa /api/estoque/movimentacoes). */
    @POST
    @Path("/{id}/estoque")
    public Produto entradaDeEstoque(@PathParam("id") long id, EntradaEstoque entrada) throws SQLException {
        NovaMovimentacao dados = new NovaMovimentacao();
        dados.setProdutoId(id);
        dados.setTipo("ENTRADA");
        dados.setQuantidade(entrada.quantidade);
        Aplicacao.estoqueServico().movimentar(dados);
        return Aplicacao.produtoServico().buscar(id); // devolve o produto com o saldo atualizado
    }
}
