package com.lojasaboaria.servico;

import com.lojasaboaria.erro.ErroAplicacao;
import com.lojasaboaria.modelo.TipoMovimentacaoMaterial;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Regras das matérias-primas que não precisam de banco.
 */
class MaterialServicoTest {

    @Test
    void entradaSomaAQuantidade() {
        assertEquals(500, MaterialServico.variacaoDe(TipoMovimentacaoMaterial.ENTRADA, 1500, 500));
    }

    @Test
    void entradaZeroFalha() {
        ErroAplicacao erro = assertThrows(ErroAplicacao.class,
                () -> MaterialServico.variacaoDe(TipoMovimentacaoMaterial.ENTRADA, 100, 0));
        assertEquals(400, erro.getStatus());
    }

    @Test
    void ajusteCalculaADiferencaParaAContagem() {
        assertEquals(-150, MaterialServico.variacaoDe(TipoMovimentacaoMaterial.AJUSTE, 1000, 850));
        assertEquals(40, MaterialServico.variacaoDe(TipoMovimentacaoMaterial.AJUSTE, 10, 50));
    }

    @Test
    void ajusteSemDiferencaFalha() {
        assertThrows(ErroAplicacao.class,
                () -> MaterialServico.variacaoDe(TipoMovimentacaoMaterial.AJUSTE, 30, 30));
    }

    @Test
    void consumoNaoPodeSerLancadoAqui() {
        // Consumo só nasce da produção de sabonetes.
        assertThrows(ErroAplicacao.class,
                () -> MaterialServico.variacaoDe(TipoMovimentacaoMaterial.CONSUMO, 100, 10));
    }

    @Test
    void tipoDeAceitaMinusculoERecusaConsumoDesconhecido() {
        assertEquals(TipoMovimentacaoMaterial.AJUSTE, MaterialServico.tipoDe(" ajuste "));
        assertThrows(ErroAplicacao.class, () -> MaterialServico.tipoDe("VENDA"));
        assertThrows(ErroAplicacao.class, () -> MaterialServico.tipoDe(null));
    }

    @Test
    void unidadeAceitaSoGMlOuUn() {
        assertEquals("g", MaterialServico.unidadeValida("G"));
        assertEquals("ml", MaterialServico.unidadeValida("ml"));
        assertEquals("un", MaterialServico.unidadeValida("un"));
        ErroAplicacao erro = assertThrows(ErroAplicacao.class, () -> MaterialServico.unidadeValida("kg"));
        assertEquals(400, erro.getStatus());
    }
}
