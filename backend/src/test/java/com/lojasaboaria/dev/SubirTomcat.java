package com.lojasaboaria.dev;

import org.apache.catalina.startup.Tomcat;

import java.io.File;

/**
 * Sobe o Tomcat 10.1 com o WAR da loja, para testar a API localmente.
 *
 * Ferramenta de DESENVOLVIMENTO (fica em src/test, não vai para o WAR).
 * Para rodar em um Tomcat instalado à mão, basta copiar target/loja-saboaria.war
 * para a pasta webapps do Tomcat. O resultado é o mesmo.
 *
 * Como executar (a partir da pasta backend, depois de "mvn package"):
 *   mvn -q dependency:build-classpath -Dmdep.outputFile=target/cp.txt
 *   java -cp "target/test-classes;target/classes;<conteúdo de target/cp.txt>" com.lojasaboaria.dev.SubirTomcat
 */
public final class SubirTomcat {

    private SubirTomcat() {
    }

    public static void main(String[] args) throws Exception {
        int porta = 8080;
        File war = new File("target/loja-saboaria.war");
        if (!war.exists()) {
            throw new IllegalStateException("WAR não encontrado. Rode 'mvn package' antes.");
        }

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(porta);
        tomcat.setBaseDir("target/tomcat-local"); // pasta de trabalho do Tomcat (logs, arquivos temporários)
        tomcat.getConnector();                    // cria o conector HTTP
        tomcat.enableNaming();                    // liga o JNDI: necessário para o DataSource do context.xml

        // Implanta o WAR no caminho /loja-saboaria (igual a copiar o WAR para webapps).
        tomcat.addWebapp("/loja-saboaria", war.getAbsolutePath());

        tomcat.start();
        System.out.println("Tomcat no ar: http://localhost:" + porta + "/loja-saboaria/api/saude");
        tomcat.getServer().await(); // fica rodando até você parar o processo (Ctrl+C)
    }
}
