# Loja de Saboaria: Java Web (Maven + Tomcat) + React

Sistema de uma loja de sabonetes artesanais. O **backend** é uma aplicação Java web (WAR) que roda no **Tomcat 10.1** e usa uma API **REST com JAX-RS (Jersey 3.1)** + **JDBC** com **SQL Server**. O **frontend** é uma aplicação React (Vite) separada, que conversa com a API.

Este projeto segue a mesma ideia do projeto Node de bolos: código comentado para aprender, estrutura padrão e front separado.

## Estrutura

```
Projeto java web Loja de Saboaria/
├── backend/                       aplicação Java web (Maven, packaging war)
│   ├── pom.xml                    dependências e build
│   └── src/
│       ├── main/java/com/lojasaboaria/
│       │   ├── banco/             InicializadorBanco: cria as tabelas ao subir
│       │   ├── config/            Aplicacao (montagem), Transacao (tudo ou nada)
│       │   ├── erro/              ErroAplicacao (erro com status HTTP)
│       │   ├── modelo/            Produto, Pedido, ItemPedido, StatusPedido...
│       │   ├── repositorio/       SQL (JDBC): ProdutoRepositorio, PedidoRepositorio
│       │   ├── servico/           regras de negócio: ProdutoServico, PedidoServico
│       │   ├── util/              Json (Gson), Validacao
│       │   └── web/               recursos JAX-RS (ProdutoRecurso...), ApiAplicacao (@ApplicationPath),
│       │                          GsonProvider (JSON) e mapeadores de erro
│       ├── main/resources/schema.sql        tabelas e dados de exemplo
│       ├── main/webapp/META-INF/context.xml DataSource do Tomcat (conexão com o SQL Server)
│       └── test/java/                       testes JUnit + SubirTomcat (Tomcat embutido p/ dev)
└── frontend/                      React + Vite (microsserviço separado)
    └── src/                       páginas, modais, componentes, services/api.js
```

### Camadas (de cima para baixo)

| Camada | Classe(s) | Responsabilidade |
|---|---|---|
| Web (JAX-RS) | `ProdutoRecurso`, `PedidoRecurso`... | cada rota é um método com `@GET`/`@POST`/`@Path`; chama o serviço e devolve o objeto, que o `GsonProvider` vira JSON |
| Serviço | `ProdutoServico`, `PedidoServico` | regras de negócio e transações |
| Repositório | `ProdutoRepositorio`, `PedidoRepositorio` | SQL, sempre com `PreparedStatement` |
| Banco | SQL Server, base `loja_saboaria` | tabelas `produtos`, `pedidos`, `itens_pedido` |

### Como o JAX-RS roda no Tomcat

O Tomcat é um *servlet container*: ele não traz JAX-RS. Por isso o Jersey vai dentro do WAR (`WEB-INF/lib`). Ao subir, o Jersey acha a classe `ApiAplicacao` (anotada com `@ApplicationPath("/api")`) e registra o servlet dele nesse caminho. Daí em diante ele lê a URL e o método HTTP e chama o método certo do recurso. Não há `web.xml`.

Erros:
- `ErroAplicacaoMapper` transforma `ErroAplicacao` em `{"erro": "..."}` com o status dele (400, 404, 409...).
- `ErroInesperadoMapper` faz o mesmo com os erros do próprio Jersey: rota inexistente (404), método não aceito (405, com o cabeçalho `Allow`) e corpo que não é JSON (415). Qualquer outro erro vira 500 com mensagem genérica, e o detalhe vai só para o log.

As rotas que recebem dados exigem `Content-Type: application/json`. A exceção é o envio da foto, que aceita o arquivo puro.

## Regras de negócio

- **Criar pedido** baixa o estoque de cada sabonete, tudo numa transação. Se faltar estoque em um item, nada é gravado (409).
- **Cancelar pedido** devolve o estoque ao catálogo e registra uma devolução no histórico.
- **Histórico de estoque:** toda movimentação (venda, cancelamento, entrada, saída, ajuste) fica gravada com o saldo depois da operação. Todo ajuste de saldo passa pelo `ControleEstoque`, que grava o saldo e o histórico na mesma transação.
- **Estoque inicial:** o estoque informado ao cadastrar um sabonete também vira uma entrada no histórico ("Estoque inicial no cadastro").
- **Matérias-primas e receita:** cada sabonete tem uma receita (quanto de cada matéria-prima entra em 1 unidade).
- **Produção:** dá baixa nas matérias-primas da receita e soma o sabonete pronto no estoque. Se faltar qualquer matéria-prima, nada é gasto e a produção é recusada (409). Venda e cancelamento continuam mexendo só no sabonete pronto.
- **Catálogo e fotos:** a aba Catálogo é a vitrine para o cliente (busca e filtro por essência). A foto de cada sabonete fica no banco (`produto_imagens`, uma por produto) e é enviada pela aba Produtos, botão **Foto**. Só aceita JPG, PNG ou WEBP de até 2 MB, e o tipo é conferido pelos primeiros bytes do arquivo, não pelo nome nem pelo que o navegador diz.
- **Ajuste de contagem:** você informa quantas unidades existem e o sistema calcula a diferença. O motivo é obrigatório.
- **Saída** não deixa o estoque ficar negativo (409).
- **Fluxo de status:** `ABERTO → PAGO → ENVIADO → ENTREGUE`, e `ABERTO` ou `PAGO → CANCELADO`. Mudanças fora desse fluxo retornam 409.
- **Produto removido** é desativado (exclusão lógica), para os pedidos antigos continuarem válidos.
- **Nome e preço** do sabonete são copiados para o item no momento da compra.

## Rotas da API

Base: `http://localhost:8080/loja-saboaria/api`

| Método | Rota | Descrição |
|---|---|---|
| GET | `/saude` | verifica se a API está no ar |
| GET | `/produtos` | lista os sabonetes ativos (`?todos=true` inclui inativos) |
| POST | `/produtos` | cadastra (201) |
| GET | `/produtos/{id}` | busca um |
| PUT | `/produtos/{id}` | altera nome, preço, essência, descrição e estoque mínimo |
| DELETE | `/produtos/{id}` | desativa |
| POST | `/produtos/{id}/estoque` | entrada de estoque: `{"quantidade": 10}` |
| GET | `/pedidos` | lista (`?status=PAGO` filtra) |
| POST | `/pedidos` | cria com baixa de estoque (201) |
| GET | `/pedidos/{id}` | detalhe com itens |
| PATCH | `/pedidos/{id}/status` | muda o status: `{"status": "PAGO"}` |
| GET | `/resumo` | totais, pedidos por status, faturamento, produtos para repor |
| GET | `/estoque/resumo` | unidades, valor em estoque, produtos para repor e zerados |
| GET | `/estoque/movimentacoes` | histórico (filtros: `?produtoId=1&tipo=SAIDA`) |
| POST | `/estoque/movimentacoes` | lança ENTRADA, SAIDA ou AJUSTE (201) |
| GET | `/materiais` | lista matérias-primas (`?todos=true` inclui inativas) |
| POST | `/materiais` | cadastra (201); estoque inicial vira ENTRADA |
| POST | `/materiais/{id}/movimentacoes` | entrada ou ajuste: `{"tipo": "ENTRADA", "quantidade": 500}` (201) |
| GET | `/materiais/movimentacoes` | histórico (filtro: `?materialId=1`) |
| GET | `/produtos/{id}/receita` | receita do sabonete (matérias-primas e quantidade por unidade) |
| PUT | `/produtos/{id}/receita` | troca a receita: `[{"materialId": 1, "quantidade": 60}]` |
| POST | `/producao` | produz: `{"produtoId": 1, "quantidade": 10}` (201) |
| GET | `/catalogo` | vitrine para o cliente: sabonetes ativos com preço, `disponivel`, `temFoto` e `fotoVersao` (sem o número do estoque) |
| GET | `/catalogo/{id}/imagem` | a foto (bytes da imagem) |
| PUT | `/catalogo/{id}/imagem` | envia ou troca a foto; o corpo é o próprio arquivo: `curl -X PUT --data-binary @foto.jpg .../catalogo/1/imagem` |
| DELETE | `/catalogo/{id}/imagem` | remove a foto |

Erros voltam como JSON: `{"erro": "mensagem"}`, com 400 (validação), 404 (não existe), 405 (método não aceito), 409 (regra de negócio), 415 (corpo sem `Content-Type: application/json`) ou 500 (erro interno, sem detalhes).

## Como rodar

### Pré-requisitos

- JDK 21 e Maven 3.9+
- SQL Server rodando em `localhost:1433` (usuário `sa`)
- Node.js 18+ (para o front)

### 1. Criar o banco

Crie a base `loja_saboaria` (o script `schema.sql` cria as tabelas ao subir a API):

```powershell
sqlcmd -S localhost -U sa -P 123 -C -Q "IF DB_ID(N'loja_saboaria') IS NULL CREATE DATABASE [loja_saboaria];"
```

### 2. Gerar o WAR e rodar os testes

```powershell
cd backend
mvn test
mvn clean package
```

O arquivo gerado é `backend/target/loja-saboaria.war`. Use `clean` sempre que apagar ou renomear uma classe: sem ele, o `.class` antigo continua em `target/` e vai junto para o WAR.

### 3a. Rodar no Tomcat instalado (o caminho "de verdade")

Copie o WAR para a pasta `webapps` do Tomcat 10.1 e suba o Tomcat:

```powershell
copy backend\target\loja-saboaria.war "C:\caminho\do\tomcat\webapps\"
```

A API fica em `http://localhost:8080/loja-saboaria/api/saude`. O Tomcat usa o `META-INF/context.xml` de dentro do WAR para criar o DataSource (senha e URL do SQL Server).

### 3b. Rodar com o Tomcat embutido (sem instalar nada)

Este é o modo usado no desenvolvimento. Ele sobe o mesmo Tomcat 10.1 pelo Maven:

```powershell
cd backend
mvn -q dependency:build-classpath "-Dmdep.outputFile=target/cp.txt"
java -cp "target/test-classes;target/classes;$(Get-Content target/cp.txt -Raw)" com.lojasaboaria.dev.SubirTomcat
```

### 4. Rodar o front

```powershell
cd frontend
npm install
npm run dev
```

Abra `http://localhost:5173` (ou a porta que o Vite indicar, se a 5173 estiver ocupada). O Vite redireciona `/api` para o Tomcat na porta 8080.

## Segurança e limitações (para estudo)

- A senha do banco está em `META-INF/context.xml` e é `123`, igual ao projeto Java de referência. **Troque antes de usar em produção.**
- Não há login: a API é pública. Em um projeto real, usaríamos autenticação (ex.: Spring Security ou tokens JWT). Isso vale também para o envio de fotos: hoje qualquer um que chegue à API pode trocar uma foto.
- A busca de pedidos no front filtra só os itens já carregados; a API ainda não pesquisa por texto.

## Testes

Os testes unitários (41) cobrem as regras puras: fluxo de status, cálculo do total, validações, as regras de estoque (entrada, saída, ajuste e devolução), as regras de matéria-prima, a conta de falta na produção e a validação da foto. Não precisam de banco. Para testar a API de ponta a ponta, rode a aplicação e use os comandos de `curl` ou a própria tela.
