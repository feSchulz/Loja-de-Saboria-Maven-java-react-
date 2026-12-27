package com.lojasaboaria.web;

import com.lojasaboaria.config.Aplicacao;
import com.lojasaboaria.modelo.Material;
import com.lojasaboaria.modelo.MovimentacaoMaterial;
import com.lojasaboaria.modelo.NovaMovimentacaoMaterial;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.util.List;

/**
 * Rotas das matérias-primas.
 *
 *   GET  /api/materiais                      lista (?todos=true inclui inativas)
 *   POST /api/materiais                      cadastra (estoque inicial vira ENTRADA)
 *   GET  /api/materiais/movimentacoes        histórico (?materialId=1)
 *   POST /api/materiais/{id}/movimentacoes   entrada ou ajuste: { "tipo": "ENTRADA", "quantidade": 500 }
 *
 * "/movimentacoes" e "/{id}/movimentacoes" não se confundem: um caminho fixo sempre
 * ganha de um caminho com variável, e eles têm números de partes diferentes.
 */
@Path("/materiais")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MaterialRecurso {

    @GET
    public List<Material> listar(@QueryParam("todos") boolean incluirInativos) throws SQLException {
        return Aplicacao.materialServico().listar(incluirInativos);
    }

    @POST
    public Response criar(Material dados) throws SQLException {
        Material criado = Aplicacao.materialServico().criar(dados);
        return Response.status(Response.Status.CREATED).entity(criado).build();
    }

    @GET
    @Path("/movimentacoes")
    public List<MovimentacaoMaterial> historico(@QueryParam("materialId") String materialId) throws SQLException {
        return Aplicacao.materialServico().historico(Parametros.numeroOpcional(materialId, "materialId"));
    }

    @POST
    @Path("/{id}/movimentacoes")
    public Response movimentar(@PathParam("id") long id, NovaMovimentacaoMaterial dados) throws SQLException {
        MovimentacaoMaterial criada = Aplicacao.materialServico().movimentar(id, dados);
        return Response.status(Response.Status.CREATED).entity(criada).build();
    }
}
