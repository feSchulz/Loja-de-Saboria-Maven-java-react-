package com.lojasaboaria.web;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Todos os outros erros também saem como JSON {"erro": "..."}, no mesmo formato do front:
 *
 *   - erros HTTP do próprio Jersey: rota inexistente (404), método não aceito (405),
 *     tipo de conteúdo não aceito (415)...
 *   - qualquer outra exceção: 500 com mensagem genérica. O detalhe vai só para o log
 *     do servidor, nunca para o cliente.
 *
 * O ErroAplicacaoMapper continua valendo para ErroAplicacao: o Jersey sempre escolhe
 * o mapeador do tipo mais próximo da exceção.
 */
@Provider
public class ErroInesperadoMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOG = Logger.getLogger(ErroInesperadoMapper.class.getName());

    @Override
    public Response toResponse(Throwable erro) {
        if (erro instanceof WebApplicationException erroHttp) {
            Response original = erroHttp.getResponse();
            // fromResponse copia o status e os cabeçalhos (ex.: "Allow: GET, PUT" no 405).
            return Response.fromResponse(original)
                    .type(MediaType.APPLICATION_JSON_TYPE)
                    .entity(Map.of("erro", mensagemPara(erroHttp)))
                    .build();
        }
        LOG.log(Level.SEVERE, "Erro inesperado na API", erro);
        return Response.status(500)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(Map.of("erro", "Erro interno do servidor."))
                .build();
    }

    /**
     * Escolhemos o texto pelo código HTTP, e não pela classe da exceção: o Jersey usa
     * classes diferentes para o mesmo código. Ex.: /api/produtos/abc também dá 404
     * (o "abc" não vira o número do @PathParam), mas por uma ParamException.
     */
    private static String mensagemPara(WebApplicationException erro) {
        int status = erro.getResponse().getStatus();
        return switch (status) {
            case 404 -> "Rota não encontrada.";
            case 405 -> "Método não permitido nesta rota.";
            case 406 -> "Tipo de resposta não disponível nesta rota.";
            case 415 -> "Tipo de conteúdo não aceito. Envie JSON (Content-Type: application/json).";
            default -> "Requisição não atendida (" + status + ").";
        };
    }
}
