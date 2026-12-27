package com.lojasaboaria.banco;

import com.lojasaboaria.config.Aplicacao;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import javax.sql.DataSource;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;

/**
 * Roda quando a aplicação sobe no Tomcat (contextInitialized) e cria as tabelas.
 *
 * ServletContextListener = "ouvinte" do ciclo de vida da aplicação web:
 * contextInitialized quando sobe, contextDestroyed quando desce.
 *
 * O script schema.sql é dividido em lotes nas linhas "GO" (o SQL Server usa essa
 * convenção; o driver JDBC não entende GO, então o Java faz a divisão).
 * Como os comandos são "IF ... IS NULL CREATE", rodar de novo não dá erro.
 */
@WebListener
public class InicializadorBanco implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        try (InputStream arquivo = getClass().getResourceAsStream("/schema.sql")) {
            if (arquivo == null) {
                throw new IllegalStateException("schema.sql não encontrado no WAR.");
            }
            String script = new String(arquivo.readAllBytes(), StandardCharsets.UTF_8);

            DataSource dataSource = Aplicacao.dataSource();
            try (Connection conexao = dataSource.getConnection();
                 Statement comando = conexao.createStatement()) {
                for (String lote : script.split("(?m)^\\s*GO\\s*$")) {
                    if (!lote.isBlank()) {
                        comando.execute(lote);
                    }
                }
            }
            evento.getServletContext().log("Banco de dados da loja pronto.");
        } catch (Exception erro) {
            // Lançar aqui faz o deploy falhar. Melhor parar cedo do que rodar sem tabelas.
            throw new IllegalStateException("Falha ao preparar o banco de dados.", erro);
        }
    }
}
