package com.lojasaboaria.erro;

/**
 * Erro "esperado" da aplicação: uma validação ou regra de negócio que não passou.
 *
 * Diferença para um erro comum: aqui sabemos exatamente o que responder ao cliente.
 * Ex.: "Produto não encontrado" -> 404; "Estoque insuficiente" -> 409.
 *
 * É uma RuntimeException (não verificada), então não precisa de "throws" em cada método.
 * O ErroAplicacaoMapper (pasta web) pega esta exceção e transforma em uma resposta JSON com o status certo.
 */
public class ErroAplicacao extends RuntimeException {

    private final int status;

    /**
     * @param status   código HTTP que será enviado (400, 404, 409...)
     * @param mensagem texto que o front vai mostrar ao usuário
     */
    public ErroAplicacao(int status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    /** Código HTTP do erro. */
    public int getStatus() {
        return status;
    }
}
