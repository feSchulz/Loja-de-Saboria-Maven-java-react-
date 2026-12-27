package com.lojasaboaria.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * O Gson configurado da aplicação (converte objetos <-> JSON).
 *
 * Quem usa: o GsonProvider (pasta web), que liga o Gson ao Jersey.
 *
 * O Gson não sabe, sozinho, lidar com LocalDateTime (datas do Java 8+), então
 * registramos um "adaptador" que escreve e lê a data no formato ISO
 * (ex.: 2026-12-20T14:30:00).
 */
public final class Json {

    /** Um único Gson para a aplicação inteira (criar um custa tempo, e ele é seguro entre threads). */
    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new AdaptadorDataHora())
            .create();

    private Json() {
    }

    public static Gson gson() {
        return GSON;
    }

    /** Ensina o Gson a tratar LocalDateTime como texto ISO. */
    private static class AdaptadorDataHora extends TypeAdapter<LocalDateTime> {

        @Override
        public void write(JsonWriter saida, LocalDateTime valor) throws IOException {
            if (valor == null) {
                saida.nullValue();
            } else {
                saida.value(valor.toString());
            }
        }

        @Override
        public LocalDateTime read(JsonReader entrada) throws IOException {
            if (entrada.peek() == JsonToken.NULL) {
                entrada.nextNull();
                return null;
            }
            return LocalDateTime.parse(entrada.nextString());
        }
    }
}
