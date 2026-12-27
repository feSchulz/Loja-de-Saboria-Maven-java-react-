package com.lojasaboaria.web;

import com.google.gson.JsonParseException;
import com.lojasaboaria.erro.ErroAplicacao;
import com.lojasaboaria.util.Json;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.ext.MessageBodyReader;
import jakarta.ws.rs.ext.MessageBodyWriter;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;

/**
 * Ensina o Jersey a ler e escrever JSON usando o Gson do projeto (Json.gson()).
 *
 *   MessageBodyReader: corpo da requisição (JSON) -> parâmetro do método (ex.: Produto)
 *   MessageBodyWriter: objeto devolvido pelo método -> corpo da resposta (JSON)
 *
 * Usamos o mesmo Gson de antes, então o JSON fica idêntico para o front
 * (datas em ISO, campos nulos omitidos).
 */
@Provider
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class GsonProvider implements MessageBodyReader<Object>, MessageBodyWriter<Object> {

    /** Tipos que o Jersey já sabe tratar como bytes/texto puros (ex.: a foto). */
    private static boolean ehTipoBruto(Class<?> tipo) {
        return InputStream.class.isAssignableFrom(tipo) || tipo == byte[].class || tipo == String.class;
    }

    @Override
    public boolean isReadable(Class<?> tipo, Type tipoGenerico, Annotation[] anotacoes, MediaType midia) {
        return !ehTipoBruto(tipo);
    }

    @Override
    public Object readFrom(Class<Object> tipo, Type tipoGenerico, Annotation[] anotacoes, MediaType midia,
                           MultivaluedMap<String, String> cabecalhos, InputStream corpo) throws IOException {
        try {
            Reader leitor = new InputStreamReader(corpo, StandardCharsets.UTF_8);
            // tipoGenerico guarda o tipo completo (ex.: List<ItemReceita>), não só "List".
            Object objeto = Json.gson().fromJson(leitor, tipoGenerico);
            if (objeto == null) {
                throw new ErroAplicacao(400, "O corpo da requisição é obrigatório.");
            }
            return objeto;
        } catch (JsonParseException erro) {
            throw new ErroAplicacao(400, "JSON inválido na requisição.");
        }
    }

    @Override
    public boolean isWriteable(Class<?> tipo, Type tipoGenerico, Annotation[] anotacoes, MediaType midia) {
        return !ehTipoBruto(tipo);
    }

    @Override
    public void writeTo(Object objeto, Class<?> tipo, Type tipoGenerico, Annotation[] anotacoes, MediaType midia,
                        MultivaluedMap<String, Object> cabecalhos, OutputStream saida)
            throws IOException, WebApplicationException {
        // charset=UTF-8: acentos (ç, ã) chegam certos no front.
        cabecalhos.putSingle("Content-Type", MediaType.APPLICATION_JSON + ";charset=UTF-8");
        Writer escritor = new OutputStreamWriter(saida, StandardCharsets.UTF_8);
        Json.gson().toJson(objeto, tipoGenerico, escritor);
        escritor.flush(); // não fechamos: quem fecha a saída é o Jersey
    }
}
