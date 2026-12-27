/**
 * CLIENTE HTTP (conversa com a API Java no Tomcat)
 * ------------------------------------------------
 * Centraliza TODAS as chamadas à API. Se a URL ou o jeito de tratar erro mudar,
 * você mexe só aqui.
 *
 * Usa a função `fetch` nativa do navegador. `fetch` devolve uma Promise:
 * `await` espera a resposta sem travar a tela.
 */

// Em desenvolvimento a URL é "/api" e o Vite redireciona para o Tomcat (vite.config.js).
const BASE_URL = import.meta.env.VITE_API_URL ?? '/api';

/**
 * Faz uma requisição e devolve o JSON. Se der erro, lança Error com uma
 * mensagem que pode ser mostrada direto ao usuário.
 */
async function requisicao(caminho, { method = 'GET', body } = {}) {
  let resposta;
  try {
    resposta = await fetch(BASE_URL + caminho, {
      method,
      headers: { 'Content-Type': 'application/json' },
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });
  } catch {
    // fetch só lança erro quando não consegue nem conectar (Tomcat desligado, rede caiu).
    throw new Error('Não foi possível conectar à API. O Tomcat está rodando na porta 8080?');
  }

  const dados = await resposta.json().catch(() => null);

  if (!resposta.ok) {
    // A API responde { "erro": "mensagem" } quando uma regra de negócio recusa algo.
    throw new Error(dados?.erro ?? `Erro inesperado (HTTP ${resposta.status}).`);
  }
  return dados;
}

/** Funções prontas para cada verbo HTTP. */
export const api = {
  get: (caminho) => requisicao(caminho),
  post: (caminho, body) => requisicao(caminho, { method: 'POST', body }),
  put: (caminho, body) => requisicao(caminho, { method: 'PUT', body }),
  patch: (caminho, body) => requisicao(caminho, { method: 'PATCH', body }),
  delete: (caminho) => requisicao(caminho, { method: 'DELETE' }),
};

/** Tamanho máximo da foto (o backend confere de novo: 2 MB). */
export const LIMITE_FOTO = 2 * 1024 * 1024;

/**
 * Envia a foto de um produto. O corpo é o PRÓPRIO arquivo (não JSON nem formulário):
 * fetch aceita um File como body e manda os bytes como estão.
 */
export async function enviarFoto(produtoId, arquivo) {
  let resposta;
  try {
    resposta = await fetch(`${BASE_URL}/catalogo/${produtoId}/imagem`, {
      method: 'PUT',
      headers: { 'Content-Type': arquivo.type || 'application/octet-stream' },
      body: arquivo,
    });
  } catch {
    throw new Error('Não foi possível conectar à API. O Tomcat está rodando na porta 8080?');
  }
  const dados = await resposta.json().catch(() => null);
  if (!resposta.ok) throw new Error(dados?.erro ?? `Erro inesperado (HTTP ${resposta.status}).`);
  return dados;
}

/**
 * Endereço da foto para usar no <img>. O "?v=" muda quando a foto é trocada,
 * e assim o navegador busca a imagem nova em vez de reaproveitar a antiga.
 */
export const urlFoto = (produtoId, versao = 0) => `${BASE_URL}/catalogo/${produtoId}/imagem?v=${versao}`;

/** Formata número como moeda brasileira: 80 -> "R$ 80,00" */
export const moeda = (valor) =>
  Number(valor ?? 0).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });

/** Formata data ISO (ex.: 2026-12-20T16:12:02) para dd/mm/aaaa hh:mm */
export const dataHora = (iso) =>
  iso ? new Date(iso).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' }) : '-';

/** Rótulos amigáveis dos status (o backend manda em MAIÚSCULAS). */
export const ROTULO_STATUS = {
  ABERTO: 'Aberto',
  PAGO: 'Pago',
  ENVIADO: 'Enviado',
  ENTREGUE: 'Entregue',
  CANCELADO: 'Cancelado',
};

/** Ordem do fluxo, usada no painel e nos chips. */
export const ORDEM_STATUS = ['ABERTO', 'PAGO', 'ENVIADO', 'ENTREGUE', 'CANCELADO'];

/** Quais status cada status pode ir (espelha StatusPedido.podeIrPara no backend). */
export const PROXIMOS_STATUS = {
  ABERTO: ['PAGO', 'CANCELADO'],
  PAGO: ['ENVIADO', 'CANCELADO'],
  ENVIADO: ['ENTREGUE'],
  ENTREGUE: [],
  CANCELADO: [],
};

/** Nível do estoque em porcentagem, para a barra visual (100% = dobro do mínimo). */
export const nivelEstoque = (produto) => {
  const alvo = Number(produto.estoqueMinimo) * 2;
  if (alvo <= 0) return 100;
  return Math.max(0, Math.min(100, (Number(produto.quantidadeEstoque) / alvo) * 100));
};

/** Estoque no mínimo ou abaixo: merece alerta. */
export const estoqueBaixo = (produto) => Number(produto.quantidadeEstoque) <= Number(produto.estoqueMinimo);
