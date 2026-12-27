package com.lojasaboaria.util;

import com.lojasaboaria.erro.ErroAplicacao;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Regras de validação reutilizáveis. Cada método devolve o valor já limpo
 * ou lança ErroAplicacao(400) com uma mensagem clara para o usuário.
 *
 * Métodos "static" pertencem à classe, não a um objeto: podem ser chamados
 * direto (Validacao.textoObrigatorio(...)) sem criar nada antes.
 * A classe é "final" e tem construtor privado: é só um agrupador de funções.
 */
public final class Validacao {

    private Validacao() {
        // Ninguém cria objeto desta classe.
    }

    /** Texto obrigatório: não pode ser vazio, e é "aparado" (sem espaços nas pontas). */
    public static String textoObrigatorio(String valor, String campo, int maximo) {
        if (valor == null || valor.isBlank()) {
            throw new ErroAplicacao(400, "O campo '" + campo + "' é obrigatório.");
        }
        String limpo = valor.trim();
        if (limpo.length() > maximo) {
            throw new ErroAplicacao(400, "O campo '" + campo + "' pode ter no máximo " + maximo + " caracteres.");
        }
        return limpo;
    }

    /** Texto opcional: vazio vira null (o banco guarda NULL, não string vazia). */
    public static String textoOpcional(String valor, String campo, int maximo) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String limpo = valor.trim();
        if (limpo.length() > maximo) {
            throw new ErroAplicacao(400, "O campo '" + campo + "' pode ter no máximo " + maximo + " caracteres.");
        }
        return limpo;
    }

    /** Dinheiro: precisa ser maior que zero. Arredonda para 2 casas decimais. */
    public static BigDecimal valorPositivo(BigDecimal valor, String campo) {
        if (valor == null || valor.signum() <= 0) {
            throw new ErroAplicacao(400, "O campo '" + campo + "' deve ser maior que zero.");
        }
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    /** Quantidade que precisa ser pelo menos 1 (ex.: unidades num pedido). */
    public static int inteiroPositivo(int valor, String campo) {
        if (valor <= 0) {
            throw new ErroAplicacao(400, "O campo '" + campo + "' deve ser maior que zero.");
        }
        return valor;
    }

    /** Quantidade que pode ser zero, mas não negativa (ex.: estoque inicial). */
    public static int inteiroNaoNegativo(int valor, String campo) {
        if (valor < 0) {
            throw new ErroAplicacao(400, "O campo '" + campo + "' não pode ser negativo.");
        }
        return valor;
    }
}
