package com.lojasaboaria.modelo;

/**
 * Foto de um sabonete: o tipo (image/jpeg, image/png ou image/webp) e os bytes do arquivo.
 */
public class ImagemProduto {

    private final String tipo;
    private final byte[] conteudo;

    public ImagemProduto(String tipo, byte[] conteudo) {
        this.tipo = tipo;
        this.conteudo = conteudo;
    }

    public String getTipo() { return tipo; }

    public byte[] getConteudo() { return conteudo; }
}
