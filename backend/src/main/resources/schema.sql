-- =====================================================================
-- Esquema do banco "loja_saboaria" (SQL Server).
-- Cada bloco só cria a tabela se ela ainda não existir, então pode rodar várias vezes.
-- Os blocos são separados por linhas com apenas GO (lidas pelo InicializadorBanco).
-- =====================================================================

-- Catálogo de sabonetes.
IF OBJECT_ID(N'dbo.produtos', N'U') IS NULL
CREATE TABLE dbo.produtos (
    id                INT IDENTITY(1,1) PRIMARY KEY,
    nome              NVARCHAR(120) NOT NULL,
    descricao         NVARCHAR(500) NULL,
    essencia          NVARCHAR(80)  NULL,
    precoVenda        DECIMAL(10,2) NOT NULL CHECK (precoVenda > 0),
    quantidadeEstoque INT           NOT NULL DEFAULT 0 CHECK (quantidadeEstoque >= 0),
    estoqueMinimo     INT           NOT NULL DEFAULT 5 CHECK (estoqueMinimo >= 0),
    ativo             BIT           NOT NULL DEFAULT 1
);
GO

-- Pedidos dos clientes. O valor total fica gravado (não recalculamos depois).
IF OBJECT_ID(N'dbo.pedidos', N'U') IS NULL
CREATE TABLE dbo.pedidos (
    id           INT IDENTITY(1,1) PRIMARY KEY,
    clienteNome  NVARCHAR(120) NOT NULL,
    clienteEmail NVARCHAR(160) NULL,
    status       NVARCHAR(20)  NOT NULL
                 CHECK (status IN ('ABERTO','PAGO','ENVIADO','ENTREGUE','CANCELADO')),
    valorTotal   DECIMAL(10,2) NOT NULL DEFAULT 0,
    dataCriacao  DATETIME2(3)  NOT NULL DEFAULT SYSDATETIME()
);
GO

-- Linhas de cada pedido. Guarda nome e preço do momento da compra (snapshot).
IF OBJECT_ID(N'dbo.itens_pedido', N'U') IS NULL
CREATE TABLE dbo.itens_pedido (
    id            INT IDENTITY(1,1) PRIMARY KEY,
    pedidoId      INT NOT NULL CONSTRAINT FK_itens_pedido FOREIGN KEY REFERENCES dbo.pedidos(id) ON DELETE CASCADE,
    produtoId     INT NOT NULL CONSTRAINT FK_itens_produto FOREIGN KEY REFERENCES dbo.produtos(id),
    nomeProduto   NVARCHAR(120) NOT NULL,
    quantidade    INT           NOT NULL CHECK (quantidade > 0),
    precoUnitario DECIMAL(10,2) NOT NULL
);
GO

-- Histórico de movimentações do estoque: cada entrada, saída, devolução ou ajuste.
-- "variacao" é a diferença com sinal (+ entrou, - saiu) e "saldoApos" é o estoque depois da operação.
IF OBJECT_ID(N'dbo.movimentacoes_estoque', N'U') IS NULL
CREATE TABLE dbo.movimentacoes_estoque (
    id         INT IDENTITY(1,1) PRIMARY KEY,
    produtoId  INT NOT NULL CONSTRAINT FK_mov_produto FOREIGN KEY REFERENCES dbo.produtos(id),
    tipo       NVARCHAR(20) NOT NULL
               CHECK (tipo IN ('ENTRADA','SAIDA','DEVOLUCAO','AJUSTE')),
    variacao   INT NOT NULL,
    saldoApos  INT NOT NULL CHECK (saldoApos >= 0),
    motivo     NVARCHAR(200) NULL,
    pedidoId   INT NULL CONSTRAINT FK_mov_pedido FOREIGN KEY REFERENCES dbo.pedidos(id),
    dataHora   DATETIME2(3) NOT NULL DEFAULT SYSDATETIME()
);
GO

-- Dados de exemplo: só entram se o catálogo estiver vazio.
IF NOT EXISTS (SELECT 1 FROM dbo.produtos)
BEGIN
    INSERT INTO dbo.produtos (nome, descricao, essencia, precoVenda, quantidadeEstoque, estoqueMinimo) VALUES
        (N'Sabonete de Lavanda', N'Glicerina com óleo essencial de lavanda', N'Lavanda', 12.00, 40, 10),
        (N'Sabonete de Alecrim', N'Sabonete artesanal de alecrim e hortelã', N'Alecrim', 14.50, 25, 10),
        (N'Sabonete de Coco com Aveia', N'Esfoliante suave, ideal para pele seca', N'Coco', 16.90, 8, 10);
END
GO

-- Matérias-primas: glicerina, óleos, manteiga, embalagem... Cada uma tem unidade (g, ml ou un).
IF OBJECT_ID(N'dbo.materiais', N'U') IS NULL
CREATE TABLE dbo.materiais (
    id                INT IDENTITY(1,1) PRIMARY KEY,
    nome              NVARCHAR(120) NOT NULL,
    unidade           NVARCHAR(10)  NOT NULL CHECK (unidade IN (N'g', N'ml', N'un')),
    quantidadeEstoque INT           NOT NULL DEFAULT 0 CHECK (quantidadeEstoque >= 0),
    estoqueMinimo     INT           NOT NULL DEFAULT 0 CHECK (estoqueMinimo >= 0),
    ativo             BIT           NOT NULL DEFAULT 1
);
GO

-- Receita: quanto de cada matéria-prima entra em UMA unidade do sabonete.
IF OBJECT_ID(N'dbo.receitas', N'U') IS NULL
CREATE TABLE dbo.receitas (
    produtoId  INT NOT NULL CONSTRAINT FK_receita_produto FOREIGN KEY REFERENCES dbo.produtos(id),
    materialId INT NOT NULL CONSTRAINT FK_receita_material FOREIGN KEY REFERENCES dbo.materiais(id),
    quantidade INT NOT NULL CHECK (quantidade > 0),
    CONSTRAINT PK_receitas PRIMARY KEY (produtoId, materialId)
);
GO

-- Histórico das matérias-primas: ENTRADA (compra), CONSUMO (usada numa produção) ou AJUSTE (contagem).
IF OBJECT_ID(N'dbo.movimentacoes_materiais', N'U') IS NULL
CREATE TABLE dbo.movimentacoes_materiais (
    id         INT IDENTITY(1,1) PRIMARY KEY,
    materialId INT NOT NULL CONSTRAINT FK_movmat_material FOREIGN KEY REFERENCES dbo.materiais(id),
    tipo       NVARCHAR(20) NOT NULL CHECK (tipo IN ('ENTRADA','CONSUMO','AJUSTE')),
    variacao   INT NOT NULL,
    saldoApos  INT NOT NULL CHECK (saldoApos >= 0),
    motivo     NVARCHAR(200) NULL,
    produtoId  INT NULL CONSTRAINT FK_movmat_produto FOREIGN KEY REFERENCES dbo.produtos(id),
    dataHora   DATETIME2(3) NOT NULL DEFAULT SYSDATETIME()
);
GO

-- Dados de exemplo das matérias-primas (só se a tabela estiver vazia).
IF NOT EXISTS (SELECT 1 FROM dbo.materiais)
BEGIN
    INSERT INTO dbo.materiais (nome, unidade, quantidadeEstoque, estoqueMinimo) VALUES
        (N'Glicerina', N'g', 2000, 300),
        (N'Óleo essencial de lavanda', N'ml', 200, 20),
        (N'Óleo essencial de alecrim', N'ml', 200, 20),
        (N'Manteiga de coco', N'g', 500, 50),
        (N'Aveia em flocos', N'g', 300, 30),
        (N'Embalagem', N'un', 100, 10);
END
GO

-- Receitas de exemplo, ligadas aos sabonetes pelo nome (só se não houver receita ainda).
IF NOT EXISTS (SELECT 1 FROM dbo.receitas)
BEGIN
    INSERT INTO dbo.receitas (produtoId, materialId, quantidade)
    SELECT p.id, m.id, v.quantidade
    FROM (VALUES
        (N'Sabonete de Lavanda', N'Glicerina', 60),
        (N'Sabonete de Lavanda', N'Óleo essencial de lavanda', 2),
        (N'Sabonete de Lavanda', N'Embalagem', 1),
        (N'Sabonete de Alecrim', N'Glicerina', 60),
        (N'Sabonete de Alecrim', N'Óleo essencial de alecrim', 2),
        (N'Sabonete de Alecrim', N'Embalagem', 1),
        (N'Sabonete de Coco com Aveia', N'Glicerina', 50),
        (N'Sabonete de Coco com Aveia', N'Manteiga de coco', 20),
        (N'Sabonete de Coco com Aveia', N'Aveia em flocos', 10),
        (N'Sabonete de Coco com Aveia', N'Embalagem', 1)
    ) AS v(produto, material, quantidade)
    JOIN dbo.produtos p ON p.nome = v.produto
    JOIN dbo.materiais m ON m.nome = v.material;
END
GO

-- Foto de cada sabonete. Fica no próprio banco (não em pasta do servidor),
-- então sobrevive a redeploys do WAR. Um produto tem no máximo uma foto.
IF OBJECT_ID(N'dbo.produto_imagens', N'U') IS NULL
CREATE TABLE dbo.produto_imagens (
    produtoId    INT PRIMARY KEY CONSTRAINT FK_imagem_produto FOREIGN KEY REFERENCES dbo.produtos(id),
    tipo         NVARCHAR(30)   NOT NULL,
    conteudo     VARBINARY(MAX) NOT NULL,
    atualizadoEm DATETIME2(3)   NOT NULL DEFAULT SYSDATETIME()
);
GO
