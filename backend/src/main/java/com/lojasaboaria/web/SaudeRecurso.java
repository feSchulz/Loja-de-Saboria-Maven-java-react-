package com.lojasaboaria.web;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.Map;

/**
 * Rota de saúde: GET /loja-saboaria/api/saude.
 * Serve para ver se a API está no ar, sem tocar no banco.
 *
 * @Path diz o pedaço da URL (somado ao "/api" do ApiAplicacao),
 * @GET diz o método HTTP e @Produces o tipo da resposta.
 */
@Path("/saude")
@Produces(MediaType.APPLICATION_JSON)
public class SaudeRecurso {

    @GET
    public Map<String, String> saude() {
        return Map.of("status", "ok", "servico", "loja-saboaria-api");
    }
}
