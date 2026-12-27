package com.lojasaboaria.web;

import com.lojasaboaria.config.Aplicacao;
import com.lojasaboaria.erro.ErroAplicacao;
import com.lojasaboaria.modelo.NovoPedido;
import com.lojasaboaria.modelo.Pedido;
import com.lojasaboaria.modelo.StatusPedido;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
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
 * Rotas de pedidos.
 *
 *   GET   /api/pedidos?status=PAGO   lista (status opcional)
 *   POST  /api/pedidos               cria (baixa o estoque)
 *   GET   /api/pedidos/{id}          detalhe com os itens
 *   PATCH /api/pedidos/{id}/status   muda o status  { "status": "PAGO" }
 */
@Path("/pedidos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PedidoRecurso {

    /** Corpo do JSON para mudar o status. */
    public static class AlteracaoStatus {
        public String status;
    }

    @GET
    public List<Pedido> listar(@QueryParam("status") String status) throws SQLException {
        return Aplicacao.pedidoServico().listar(statusDoTexto(status));
    }

    @POST
    public Response criar(NovoPedido dados) throws SQLException {
        Pedido criado = Aplicacao.pedidoServico().criar(dados);
        return Response.status(Response.Status.CREATED).entity(criado).build();
    }

    @GET
    @Path("/{id}")
    public Pedido buscar(@PathParam("id") long id) throws SQLException {
        return Aplicacao.pedidoServico().buscar(id);
    }

    @PATCH
    @Path("/{id}/status")
    public Pedido alterarStatus(@PathParam("id") long id, AlteracaoStatus alteracao) throws SQLException {
        StatusPedido novo = statusDoTexto(alteracao.status);
        if (novo == null) {
            throw new ErroAplicacao(400, "Informe um status.");
        }
        return Aplicacao.pedidoServico().alterarStatus(id, novo);
    }

    /**
     * Converte texto em StatusPedido. Vazio ou ausente vira null (= "sem filtro").
     * Texto desconhecido vira 400 com a lista de opções válidas.
     */
    private static StatusPedido statusDoTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return StatusPedido.valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException erro) {
            throw new ErroAplicacao(400, "Status inválido. Use: ABERTO, PAGO, ENVIADO, ENTREGUE ou CANCELADO.");
        }
    }
}
