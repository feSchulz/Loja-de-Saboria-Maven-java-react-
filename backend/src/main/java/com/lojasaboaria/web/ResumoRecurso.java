package com.lojasaboaria.web;

import com.lojasaboaria.config.Aplicacao;
import com.lojasaboaria.modelo.Resumo;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.sql.SQLException;

/**
 * GET /api/resumo: números para o painel (totais, por status, faturamento, estoque baixo).
 */
@Path("/resumo")
@Produces(MediaType.APPLICATION_JSON)
public class ResumoRecurso {

    @GET
    public Resumo resumo() throws SQLException {
        return Aplicacao.pedidoServico().resumo();
    }
}
