package com.lojasaboaria.servico;

import com.lojasaboaria.erro.ErroAplicacao;
import com.lojasaboaria.modelo.TipoMovimentacao;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Testes das regras de estoque que não precisam de banco.
 * calcularVariacao é "pura": recebe números e devolve a variação.
 */
class EstoqueServicoTest {

    @Test
    void entradaSomaAQuantidadeAoEstoque() {
        assertEquals(10, EstoqueServico.calcularVariacao(TipoMovimentacao.ENTRADA, 5, 10));
    }

    @Test
    void entradaComQuantidadeZeroFalha() {
        ErroAplicacao erro = assertThrows(ErroAplicacao.class,
                () -> EstoqueServico.calcularVariacao(TipoMovimentacao.ENTRADA, 5, 0));
        assertEquals(400, erro.getStatus());
    }

    @Test
    void saidaSubtraiQuandoHaEstoqueSuficiente() {
        assertEquals(-3, EstoqueServico.calcularVariacao(TipoMovimentacao.SAIDA, 5, 3));
    }

    @Test
    void saidaMaiorQueOEstoqueFalhaComConflito() {
        ErroAplicacao erro = assertThrows(ErroAplicacao.class,
                () -> EstoqueServico.calcularVariacao(TipoMovimentacao.SAIDA, 2, 3));
        assertEquals(409, erro.getStatus());
    }

    @Test
    void saidaDeProdutoZeradoFalhaComConflito() {
        ErroAplicacao erro = assertThrows(ErroAplicacao.class,
                () -> EstoqueServico.calcularVariacao(TipoMovimentacao.SAIDA, 0, 1));
        assertEquals(409, erro.getStatus());
    }

    @Test
    void ajusteCalculaADiferencaParaAContagem() {
        // Sistema diz 10, contagem real é 6: saiu 4.
        assertEquals(-4, EstoqueServico.calcularVariacao(TipoMovimentacao.AJUSTE, 10, 6));
        // Sistema diz 3, contagem real é 10: entrou 7.
        assertEquals(7, EstoqueServico.calcularVariacao(TipoMovimentacao.AJUSTE, 3, 10));
    }

    @Test
    void ajusteSemDiferencaFalha() {
        ErroAplicacao erro = assertThrows(ErroAplicacao.class,
                () -> EstoqueServico.calcularVariacao(TipoMovimentacao.AJUSTE, 5, 5));
        assertEquals(400, erro.getStatus());
    }

    @Test
    void devolucaoNaoPodeSerCalculadaAqui() {
        // Devolução só nasce do cancelamento de pedido (PedidoServico).
        assertThrows(ErroAplicacao.class,
                () -> EstoqueServico.calcularVariacao(TipoMovimentacao.DEVOLUCAO, 5, 1));
    }

    @Test
    void tipoDeAceitaMinusculoComEspacos() {
        assertEquals(TipoMovimentacao.SAIDA, EstoqueServico.tipoDe(" saida "));
    }

    @Test
    void tipoDeRejeitaTipoDesconhecidoEVazio() {
        assertThrows(ErroAplicacao.class, () -> EstoqueServico.tipoDe("VENDA"));
        assertThrows(ErroAplicacao.class, () -> EstoqueServico.tipoDe(null));
        assertThrows(ErroAplicacao.class, () -> EstoqueServico.tipoDe("  "));
    }
}
