package com.lojasaboaria.web;

import com.lojasaboaria.config.Aplicacao;
import com.lojasaboaria.modelo.NovaProducao;
import com.lojasaboaria.modelo.ResultadoProducao;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;

/**
 * Rota da produção: POST /api/producao  { "produtoId": 1, "quantidade": 10 }
 *
 * Dá baixa nas matérias-primas da receita e soma os sabonetes prontos no estoque.
 */
@Path("/producao")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProducaoRecurso {

    @POST
    public Response produzir(NovaProducao dados) throws SQLException {
        ResultadoProducao resultado = Aplicacao.producaoServico().produzir(dados);
        return Response.status(Response.Status.CREATED).entity(resultado).build();
    }
}
