package com.lojasaboaria.util;

import com.lojasaboaria.erro.ErroAplicacao;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Testa as validações: entradas inválidas devem virar ErroAplicacao com status 400. */
class ValidacaoTest {

    @Test
    void textoObrigatorioRecusaVazioENulo() {
        ErroAplicacao nulo = assertThrows(ErroAplicacao.class,
                () -> Validacao.textoObrigatorio(null, "nome", 120));
        assertEquals(400, nulo.getStatus());

        assertThrows(ErroAplicacao.class, () -> Validacao.textoObrigatorio("   ", "nome", 120));
    }

    @Test
    void textoObrigatorioRemoveEspacosDasPontas() {
        assertEquals("Lavanda", Validacao.textoObrigatorio("  Lavanda  ", "nome", 120));
    }

    @Test
    void textoObrigatorioRecusaTextoMaiorQueOLimite() {
        assertThrows(ErroAplicacao.class, () -> Validacao.textoObrigatorio("abcdef", "nome", 5));
    }

    @Test
    void textoOpcionalVazioViraNull() {
        assertNull(Validacao.textoOpcional("   ", "descricao", 500));
        assertNull(Validacao.textoOpcional(null, "descricao", 500));
    }

    @Test
    void valorPositivoRecusaZeroENegativo() {
        assertThrows(ErroAplicacao.class, () -> Validacao.valorPositivo(BigDecimal.ZERO, "precoVenda"));
        assertThrows(ErroAplicacao.class, () -> Validacao.valorPositivo(new BigDecimal("-1"), "precoVenda"));
        assertThrows(ErroAplicacao.class, () -> Validacao.valorPositivo(null, "precoVenda"));
    }

    @Test
    void valorPositivoArredondaParaDuasCasas() {
        assertEquals(new BigDecimal("12.00"), Validacao.valorPositivo(new BigDecimal("12"), "precoVenda"));
    }

    @Test
    void inteiroPositivoRecusaZero() {
        assertThrows(ErroAplicacao.class, () -> Validacao.inteiroPositivo(0, "quantidade"));
        assertEquals(3, Validacao.inteiroPositivo(3, "quantidade"));
    }

    @Test
    void inteiroNaoNegativoAceitaZeroMasRecusaNegativo() {
        assertEquals(0, Validacao.inteiroNaoNegativo(0, "estoque"));
        assertThrows(ErroAplicacao.class, () -> Validacao.inteiroNaoNegativo(-1, "estoque"));
    }
}
