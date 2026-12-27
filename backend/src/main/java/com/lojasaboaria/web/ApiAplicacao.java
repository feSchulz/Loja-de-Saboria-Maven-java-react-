package com.lojasaboaria.web;

import jakarta.ws.rs.ApplicationPath;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.server.ServerProperties;

/**
 * Ponto de entrada da API REST (JAX-RS).
 *
 * @ApplicationPath("/api"): todas as rotas ficam embaixo de /loja-saboaria/api/...
 * Ao subir o WAR, o Jersey encontra esta classe sozinho e registra o servlet dele
 * no Tomcat para esse caminho. Por isso não precisamos de web.xml nem de @WebServlet.
 *
 * ResourceConfig é a versão do Jersey de jakarta.ws.rs.core.Application. Listamos
 * as classes à mão (em vez de varrer o pacote) para ficar claro o que a API tem.
 */
@ApplicationPath("/api")
public class ApiAplicacao extends ResourceConfig {

    public ApiAplicacao() {
        // Recursos: as classes com @Path. Cada uma cuida de um pedaço da URL.
        register(SaudeRecurso.class);
        register(ResumoRecurso.class);
        register(ProdutoRecurso.class);
        register(PedidoRecurso.class);
        register(EstoqueRecurso.class);
        register(MaterialRecurso.class);
        register(ProducaoRecurso.class);
        register(CatalogoRecurso.class);

        // Provedores: peças que o Jersey usa em todas as rotas.
        register(GsonProvider.class);          // objeto Java <-> JSON (com Gson)
        register(ErroAplicacaoMapper.class);   // ErroAplicacao -> {"erro": "..."} com o status dele
        register(ErroInesperadoMapper.class);  // 404/405 do Jersey e erros não previstos

        // O Jersey publica uma descrição automática em /api/application.wadl. Não usamos.
        property(ServerProperties.WADL_FEATURE_DISABLE, true);
    }
}
