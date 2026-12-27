package com.lojasaboaria.web;

import com.lojasaboaria.erro.ErroAplicacao;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

/**
 * Transforma ErroAplicacao (regra de negócio que não passou) em resposta JSON:
 *   status do erro (400, 404, 409...) e corpo {"erro": "mensagem para o usuário"}.
 *
 * ExceptionMapper é o jeito JAX-RS de centralizar o tratamento de erros: os recursos
 * só lançam a exceção, e o Jersey chama este mapeador para montar a resposta.
 */
@Provider
public class ErroAplicacaoMapper implements ExceptionMapper<ErroAplicacao> {

    @Override
    public Response toResponse(ErroAplicacao erro) {
        return Response.status(erro.getStatus())
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(Map.of("erro", erro.getMessage()))
                .build();
    }
}
