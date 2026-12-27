/**
 * PÁGINA: PAINEL (visão geral da loja)
 * ------------------------------------
 * Junta dois pedidos à API: o resumo (totais e faturamento) e a lista de produtos
 * (para mostrar o que precisa de reposição). Cada um tem seu próprio useApi,
 * então uma falha em um não derruba o outro.
 */

import { useApi } from '../hooks/useApi.js';
import { estoqueBaixo, moeda, nivelEstoque, ORDEM_STATUS, ROTULO_STATUS } from '../services/api.js';

export default function PainelPage() {
  const resumoApi = useApi('/resumo');
  const produtosApi = useApi('/produtos');

  function atualizarTudo() {
    resumoApi.recarregar();
    produtosApi.recarregar();
  }

  if (resumoApi.erro) {
    return (
      <section>
        <p className="aviso-erro">{resumoApi.erro}</p>
        <button type="button" className="btn-secundario" onClick={resumoApi.recarregar}>Tentar de novo</button>
      </section>
    );
  }
  if (resumoApi.carregando && !resumoApi.dados) {
    return <p className="texto-suave">Carregando painel...</p>;
  }
  if (!resumoApi.dados) return null;

  const resumo = resumoApi.dados;
  const total = resumo.totalPedidos;
  const emReposicao = (produtosApi.dados ?? []).filter(estoqueBaixo);
  const dataTexto = new Date().toLocaleDateString('pt-BR', {
    weekday: 'long', day: '2-digit', month: 'long', year: 'numeric',
  });
  const hoje = dataTexto.charAt(0).toUpperCase() + dataTexto.slice(1);

  return (
    <section>
      <div className="cabecalho-pagina">
        <div>
          <h2>Visão geral</h2>
          <p className="subtitulo">{hoje}</p>
        </div>
        <button type="button" className="btn-secundario" onClick={atualizarTudo}>Atualizar</button>
      </div>

      <div className="kpis">
        <Kpi titulo="Pedidos no total" valor={total} />
        <Kpi titulo="Em andamento" valor={resumo.pedidosEmAndamento} />
        <Kpi titulo="Faturamento (sem cancelados)" valor={moeda(resumo.faturamentoTotal)} tom="verde" />
        <Kpi
          titulo="Produtos para repor"
          valor={resumo.produtosComEstoqueBaixo}
          tom={resumo.produtosComEstoqueBaixo > 0 ? 'vermelho' : undefined}
        />
      </div>

      <div className="duas-colunas">
        <div className="painel">
          <h3>Pedidos por status</h3>
          <ul className="barras">
            {ORDEM_STATUS.map((status) => {
              const quantidade = resumo.porStatus[status] ?? 0;
              const porcentagem = total > 0 ? (quantidade / total) * 100 : 0;
              return (
                <li key={status}>
                  <div className="barra-linha">
                    <span>{ROTULO_STATUS[status]}</span>
                    <strong>{quantidade}</strong>
                  </div>
                  <div className="barra">
                    <div className={`barra-preenchimento status-${status}`} style={{ width: `${porcentagem}%` }} />
                  </div>
                </li>
              );
            })}
          </ul>
        </div>

        <div className="painel">
          <h3>Estoque para repor</h3>
          {produtosApi.erro && <p className="aviso-erro">{produtosApi.erro}</p>}
          {!produtosApi.erro && emReposicao.length === 0 && (
            <p className="vazio-pequeno">Tudo certo: nenhum sabonete abaixo do mínimo.</p>
          )}
          {emReposicao.length > 0 && (
            <ul className="barras">
              {emReposicao.map((produto) => (
                <li key={produto.id} className="barra-alerta">
                  <div className="barra-linha">
                    <span>{produto.nome}</span>
                    <strong>{produto.quantidadeEstoque} un.</strong>
                  </div>
                  <div className="barra">
                    <div className="barra-preenchimento" style={{ width: `${nivelEstoque(produto)}%` }} />
                  </div>
                  <div className="texto-suave">mínimo {produto.estoqueMinimo} un.</div>
                </li>
              ))}
            </ul>
          )}
        </div>
      </div>
    </section>
  );
}

/** Cartão de indicador. `tom` ("verde" ou "vermelho") muda a cor de destaque. */
function Kpi({ titulo, valor, tom }) {
  const classes = ['kpi', tom && `kpi-${tom}`].filter(Boolean).join(' ');
  return (
    <div className={classes}>
      <div className="kpi-corpo">
        <span className="kpi-titulo">{titulo}</span>
        <strong>{valor}</strong>
      </div>
    </div>
  );
}
