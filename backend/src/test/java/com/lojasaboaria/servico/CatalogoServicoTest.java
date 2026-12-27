package com.lojasaboaria.servico;

import com.lojasaboaria.erro.ErroAplicacao;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Validação da foto pela assinatura dos bytes (sem banco).
 */
class CatalogoServicoTest {

    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0};
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0};
    private static final byte[] WEBP = {'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P', 0};

    @Test
    void reconheceJpegPngEWebp() {
        assertEquals("image/jpeg", CatalogoServico.validarFoto(JPEG));
        assertEquals("image/png", CatalogoServico.validarFoto(PNG));
        assertEquals("image/webp", CatalogoServico.validarFoto(WEBP));
    }

    @Test
    void recusaArquivoQueNaoEImagemMesmoComNomeDeImagem() {
        // Um texto (ou script) renomeado para .png continua sendo texto: a assinatura denuncia.
        byte[] texto = "<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8);
        assertNull(CatalogoServico.detectarTipo(texto));
        ErroAplicacao erro = assertThrows(ErroAplicacao.class, () -> CatalogoServico.validarFoto(texto));
        assertEquals(400, erro.getStatus());
    }

    @Test
    void recusaArquivoVazio() {
        assertThrows(ErroAplicacao.class, () -> CatalogoServico.validarFoto(new byte[0]));
        assertThrows(ErroAplicacao.class, () -> CatalogoServico.validarFoto(null));
    }

    @Test
    void recusaFotoMaiorQueOLimite() {
        byte[] grande = new byte[CatalogoServico.LIMITE_BYTES + 1];
        System.arraycopy(JPEG, 0, grande, 0, JPEG.length); // é um JPEG válido, mas grande demais
        ErroAplicacao erro = assertThrows(ErroAplicacao.class, () -> CatalogoServico.validarFoto(grande));
        assertEquals("A foto pode ter no máximo 2 MB.", erro.getMessage());
    }

    @Test
    void aceitaFotoNoLimiteExato() {
        byte[] noLimite = new byte[CatalogoServico.LIMITE_BYTES];
        System.arraycopy(PNG, 0, noLimite, 0, PNG.length);
        assertEquals("image/png", CatalogoServico.validarFoto(noLimite));
    }
}
