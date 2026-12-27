package com.lojasaboaria.servico;

import com.lojasaboaria.modelo.ItemReceita;
import com.lojasaboaria.modelo.Material;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testa a conta de falta de matéria-prima (método puro, sem banco).
 */
class ProducaoServicoTest {

    private static ItemReceita item(long materialId, String nome, String unidade, int quantidade) {
        ItemReceita item = new ItemReceita();
        item.setMaterialId(materialId);
        item.setMaterialNome(nome);
        item.setUnidade(unidade);
        item.setQuantidade(quantidade);
        return item;
    }

    private static Material material(long id, String nome, int saldo) {
        Material material = new Material();
        material.setId(id);
        material.setNome(nome);
        material.setQuantidadeEstoque(saldo);
        return material;
    }

    @Test
    void semFaltaQuandoOSaldoCobreAProducaoInteira() {
        List<ItemReceita> receita = List.of(item(1, "Glicerina", "g", 60), item(2, "Embalagem", "un", 1));
        Map<Long, Material> travados = Map.of(
                1L, material(1, "Glicerina", 600),
                2L, material(2, "Embalagem", 10));

        // 10 sabonetes: 600 g de glicerina (exatamente o saldo) e 10 embalagens.
        assertTrue(ProducaoServico.faltas(10, receita, travados).isEmpty());
    }

    @Test
    void listaSoAsMateriasQueFaltam() {
        List<ItemReceita> receita = List.of(item(1, "Glicerina", "g", 60), item(2, "Embalagem", "un", 1));
        Map<Long, Material> travados = Map.of(
                1L, material(1, "Glicerina", 200),
                2L, material(2, "Embalagem", 50));

        List<String> faltas = ProducaoServico.faltas(10, receita, travados);

        assertEquals(1, faltas.size());
        assertEquals("Glicerina (precisa 600 g, tem 200 g)", faltas.get(0));
    }

    @Test
    void materialAusenteContaComoSaldoZero() {
        List<ItemReceita> receita = List.of(item(9, "Manteiga de coco", "g", 20));

        List<String> faltas = ProducaoServico.faltas(1, receita, Map.of());

        assertEquals(1, faltas.size());
        assertEquals("Manteiga de coco (precisa 20 g, tem 0 g)", faltas.get(0));
    }
}
