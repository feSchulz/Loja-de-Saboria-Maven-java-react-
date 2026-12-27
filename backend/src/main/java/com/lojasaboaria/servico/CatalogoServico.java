package com.lojasaboaria.servico;

import com.lojasaboaria.config.Transacao;
import com.lojasaboaria.erro.ErroAplicacao;
import com.lojasaboaria.modelo.ImagemProduto;
import com.lojasaboaria.modelo.ItemCatalogo;
import com.lojasaboaria.repositorio.ImagemRepositorio;
import com.lojasaboaria.repositorio.ProdutoRepositorio;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.List;

/**
 * Catálogo para os clientes e as fotos dos sabonetes.
 *
 * SEGURANÇA DA FOTO: não confiamos no tipo que o navegador diz (Content-Type),
 * porque qualquer um pode mandar um arquivo qualquer dizendo "sou uma imagem".
 * Olhamos os primeiros bytes do arquivo (a "assinatura") e só aceitamos JPG, PNG e WEBP.
 * O tipo gravado é o que NÓS detectamos.
 */
public class CatalogoServico {

    /** Tamanho máximo da foto: 2 MB. */
    public static final int LIMITE_BYTES = 2 * 1024 * 1024;

    private final DataSource dataSource;
    private final ProdutoRepositorio produtos;
    private final ImagemRepositorio imagens;

    public CatalogoServico(DataSource dataSource, ProdutoRepositorio produtos, ImagemRepositorio imagens) {
        this.dataSource = dataSource;
        this.produtos = produtos;
        this.imagens = imagens;
    }

    /** Sabonetes ativos, com preço, disponibilidade e se têm foto. */
    public List<ItemCatalogo> listar() throws SQLException {
        return Transacao.executar(dataSource, imagens::listarCatalogo);
    }

    /** Grava ou troca a foto do sabonete. */
    public void salvarFoto(long produtoId, byte[] conteudo) throws SQLException {
        String tipo = validarFoto(conteudo);
        Transacao.executar(dataSource, conexao -> {
            produtos.buscarPorId(conexao, produtoId)
                    .orElseThrow(() -> new ErroAplicacao(404, "Produto não encontrado."));
            imagens.salvar(conexao, produtoId, tipo, conteudo);
            return null;
        });
    }

    public ImagemProduto buscarFoto(long produtoId) throws SQLException {
        return Transacao.executar(dataSource, conexao -> imagens.buscar(conexao, produtoId)
                .orElseThrow(() -> new ErroAplicacao(404, "Este produto ainda não tem foto.")));
    }

    public void removerFoto(long produtoId) throws SQLException {
        Transacao.executar(dataSource, conexao -> {
            if (imagens.apagar(conexao, produtoId) == 0) {
                throw new ErroAplicacao(404, "Este produto ainda não tem foto.");
            }
            return null;
        });
    }

    /**
     * Confere o arquivo e devolve o tipo detectado. Método puro (sem banco), testável.
     * Lança 400 se estiver vazio, for grande demais ou não for JPG, PNG ou WEBP.
     */
    static String validarFoto(byte[] conteudo) {
        if (conteudo == null || conteudo.length == 0) {
            throw new ErroAplicacao(400, "Envie o arquivo da foto.");
        }
        if (conteudo.length > LIMITE_BYTES) {
            throw new ErroAplicacao(400, "A foto pode ter no máximo 2 MB.");
        }
        String tipo = detectarTipo(conteudo);
        if (tipo == null) {
            throw new ErroAplicacao(400, "Formato não aceito. Use uma foto JPG, PNG ou WEBP.");
        }
        return tipo;
    }

    /** Lê a assinatura do arquivo (os primeiros bytes). Devolve null se não reconhecer. */
    static String detectarTipo(byte[] b) {
        if (b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        if (b.length >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G'
                && b[4] == 0x0D && b[5] == 0x0A && b[6] == 0x1A && b[7] == 0x0A) {
            return "image/png";
        }
        if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
            return "image/webp";
        }
        return null;
    }
}
