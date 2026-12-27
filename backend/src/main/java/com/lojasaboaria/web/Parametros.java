package com.lojasaboaria.web;

import com.lojasaboaria.erro.ErroAplicacao;

/**
 * Conversão dos filtros da URL (?produtoId=1).
 *
 * Por que receber String e converter aqui, e não declarar "@QueryParam Long"?
 * Se o JAX-RS não conseguir converter um parâmetro sozinho, ele responde 404 sem
 * explicar nada. Convertendo à mão, devolvemos 400 com uma mensagem clara.
 */
final class Parametros {

    private Parametros() {
    }

    /** Número opcional: vazio ou ausente vira null (= sem filtro). */
    static Long numeroOpcional(String texto, String nomeDoFiltro) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(texto.trim());
        } catch (NumberFormatException erro) {
            throw new ErroAplicacao(400, "O filtro " + nomeDoFiltro + " precisa ser um número.");
        }
    }
}
