package com.lojasaboaria.web;

import com.lojasaboaria.config.Aplicacao;
import com.lojasaboaria.modelo.ImagemProduto;
import com.lojasaboaria.modelo.ItemCatalogo;
import com.lojasaboaria.servico.CatalogoServico;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Rotas do catálogo e das fotos.
 *
 *   GET    /api/catalogo                 sabonetes para o cliente (sem o número do estoque)
 *   GET    /api/catalogo/{id}/imagem     a foto (bytes da imagem, não JSON)
 *   PUT    /api/catalogo/{id}/imagem     envia ou troca a foto: o corpo é o próprio arquivo
 *   DELETE /api/catalogo/{id}/imagem     remove a foto
 */
@Path("/catalogo")
@Produces(MediaType.APPLICATION_JSON)
public class CatalogoRecurso {

    @GET
    public List<ItemCatalogo> listar() throws SQLException {
        return Aplicacao.catalogoServico().listar();
    }

    /** Responde com os bytes da imagem e o tipo certo, para o navegador mostrar no <img>. */
    @GET
    @Path("/{id}/imagem")
    @Produces({"image/jpeg", "image/png", "image/webp", MediaType.APPLICATION_JSON})
    public Response foto(@PathParam("id") long id) throws SQLException {
        ImagemProduto imagem = Aplicacao.catalogoServico().buscarFoto(id);
        return Response.ok(imagem.getConteudo(), imagem.getTipo())
                // no-cache: o navegador confere de novo a cada vez, então a foto trocada aparece na hora.
                .header("Cache-Control", "no-cache")
                // nosniff: o navegador não tenta "adivinhar" outro tipo para o arquivo.
                .header("X-Content-Type-Options", "nosniff")
                .build();
    }

    /**
     * O corpo é o arquivo da foto, de qualquer tipo (o serviço confere os bytes de verdade).
     * Recebemos um InputStream, e não byte[], para ler no máximo LIMITE + 1 byte:
     * se vier mais que isso, a validação recusa sem carregar um arquivo gigante na memória.
     */
    @PUT
    @Path("/{id}/imagem")
    @Consumes(MediaType.WILDCARD)
    public Map<String, String> salvarFoto(@PathParam("id") long id, InputStream corpo)
            throws SQLException, IOException {
        byte[] conteudo = corpo.readNBytes(CatalogoServico.LIMITE_BYTES + 1);
        Aplicacao.catalogoServico().salvarFoto(id, conteudo);
        return Map.of("mensagem", "Foto salva.");
    }

    @DELETE
    @Path("/{id}/imagem")
    public Map<String, String> removerFoto(@PathParam("id") long id) throws SQLException {
        Aplicacao.catalogoServico().removerFoto(id);
        return Map.of("mensagem", "Foto removida.");
    }
}
