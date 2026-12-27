package com.lojasaboaria.web;

import com.lojasaboaria.config.Aplicacao;
import com.lojasaboaria.modelo.MovimentacaoEstoque;
import com.lojasaboaria.modelo.NovaMovimentacao;
import com.lojasaboaria.modelo.ResumoEstoque;
import com.lojasaboaria.modelo.TipoMovimentacao;
import com.lojasaboaria.servico.EstoqueServico;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.util.List;

/**
 * Rotas da tela de estoque.
 *
 *   GET  /api/estoque/resumo          números do topo da tela
 *   GET  /api/estoque/movimentacoes   histórico (filtros: ?produtoId=1&tipo=SAIDA)
 *   POST /api/estoque/movimentacoes   lança ENTRADA, SAIDA ou AJUSTE
 */
@Path("/estoque")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EstoqueRecurso {

    @GET
    @Path("/resumo")
    public ResumoEstoque resumo() throws SQLException {
        return Aplicacao.estoqueServico().resumo();
    }

    @GET
    @Path("/movimentacoes")
    public List<MovimentacaoEstoque> historico(@QueryParam("produtoId") String produtoId,
                                               @QueryParam("tipo") String tipo) throws SQLException {
        TipoMovimentacao filtroTipo = (tipo == null || tipo.isBlank()) ? null : EstoqueServico.tipoDe(tipo);
        return Aplicacao.estoqueServico()
                .listarMovimentacoes(Parametros.numeroOpcional(produtoId, "produtoId"), filtroTipo);
    }

    @POST
    @Path("/movimentacoes")
    public Response movimentar(NovaMovimentacao dados) throws SQLException {
        MovimentacaoEstoque criada = Aplicacao.estoqueServico().movimentar(dados);
        return Response.status(Response.Status.CREATED).entity(criada).build();
    }
}
