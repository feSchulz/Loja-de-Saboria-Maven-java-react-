package com.lojasaboaria.config;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Executa um bloco de código dentro de UMA transação do banco.
 *
 * Transação = "tudo ou nada". Ex.: ao criar um pedido, baixamos o estoque E gravamos
 * o pedido. Se a gravação falhar, o estoque NÃO pode ter sido baixado pela metade.
 *
 * Como funciona:
 *   1. Pega uma conexão do pool e desliga o autocommit (cada comando não grava sozinho).
 *   2. Roda o trabalho. Se não deu erro, COMMIT (grava tudo).
 *   3. Se deu erro, ROLLBACK (desfaz tudo) e relança o erro.
 *   4. Liga o autocommit de volta e devolve a conexão ao pool.
 *
 * Uso:  Transacao.executar(dataSource, c -> repositorio.listar(c));
 */
public final class Transacao {

    private Transacao() {
    }

    /** O trabalho a executar: recebe a conexão e devolve um resultado. */
    @FunctionalInterface
    public interface Trabalho<T> {
        T executar(Connection conexao) throws SQLException;
    }

    public static <T> T executar(DataSource dataSource, Trabalho<T> trabalho) throws SQLException {
        // try-with-resources: a conexão é devolvida ao pool no fim, mesmo com erro.
        try (Connection conexao = dataSource.getConnection()) {
            conexao.setAutoCommit(false);
            try {
                T resultado = trabalho.executar(conexao);
                conexao.commit();
                return resultado;
            } catch (SQLException | RuntimeException erro) {
                conexao.rollback(); // desfaz tudo o que foi feito nesta transação
                throw erro;
            } finally {
                conexao.setAutoCommit(true); // devolve a conexão no estado normal
            }
        }
    }
}
