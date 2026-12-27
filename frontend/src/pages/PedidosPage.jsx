/**
 * PÁGINA: PEDIDOS
 * ---------------
 * Cartões de pedidos com filtro por status (chips), busca e os modais de
 * novo pedido e de detalhes. Os filtros ficam aqui porque a lista depende deles.
 *
 * Quando o filtro muda, o caminho do useApi muda ("/pedidos?status=PAGO") e o hook
 * busca de novo sozinho.
 */

import { useState } from 'react';
import { useApi } from '../hooks/useApi.js';
import StatusBadge from '../components/StatusBadge.jsx';
import NovoPedidoModal from '../components/modais/NovoPedidoModal.jsx';
import DetalhesPedidoModal from '../components/modais/DetalhesPedidoModal.jsx';
import { dataHora, moeda, ORDEM_STATUS, ROTULO_STATUS } from '../services/api.js';

export default function PedidosPage() {
  const [filtroStatus, setFiltroStatus] = useState('');
  const [busca, setBusca] = useState('');
  const [novoAberto, setNovoAberto] = useState(false);
  const [pedidoAberto, setPedidoAberto] = useState(null); // id do pedido com modal de detalhes

  const pedidosApi = useApi(filtroStatus ? `/pedidos?status=${filtroStatus}` : '/pedidos');
  const resumoApi = useApi('/resumo');   // contagens para os chips
  const produtosApi = useApi('/produtos'); // lista para o formulário de novo pedido

  function atualizarTudo() {
    pedidosApi.recarregar();
    resumoApi.recarregar();
    produtosApi.recarregar();
  }

  // A busca filtra só os pedidos já carregados (a API devolve a lista inteira).
  const termo = busca.trim().toLowerCase();
  const lista = pedidosApi.dados ?? [];
  const pedidos = termo
    ? lista.filter((p) => p.clienteNome.toLowerCase().includes(termo) || String(p.id).includes(termo))
    : lista;

  const resumo = resumoApi.dados;
  const produtosDisponiveis = (produtosApi.dados ?? []).filter((p) => p.quantidadeEstoque > 0);

  const chips = [
    { valor: '', rotulo: 'Todos', quantidade: resumo?.totalPedidos },
    ...ORDEM_STATUS.map((valor) => ({
      valor,
      rotulo: ROTULO_STATUS[valor],
      quantidade: resumo?.porStatus?.[valor],
    })),
  ];

  return (
    <section>
      <div className="cabecalho-pagina">
        <div>
          <h2>Pedidos</h2>
          <p className="subtitulo">
            {resumo ? `${resumo.pedidosEmAndamento} em andamento · ${resumo.totalPedidos} no total` : 'Carregando...'}
          </p>
        </div>
        <button
          type="button"
          className="btn-primario"
          onClick={() => setNovoAberto(true)}
          disabled={produtosDisponiveis.length === 0}
          title={produtosDisponiveis.length === 0 ? 'Não há sabonetes com estoque' : ''}
        >
          + Novo pedido
        </button>
      </div>

      <div className="chips-filtro" role="group" aria-label="Filtrar por status">
        {chips.map((chip) => {
          const ativo = filtroStatus === chip.valor;
          return (
            <button
              key={chip.valor || 'todos'}
              type="button"
              className={ativo ? 'chip ativo' : 'chip'}
              aria-pressed={ativo}
              onClick={() => setFiltroStatus(chip.valor)}
            >
              {chip.rotulo}
              <span className="chip-contagem">{chip.quantidade ?? '–'}</span>
            </button>
          );
        })}
      </div>

      <div className="barra-ferramentas">
        <input
          type="search"
          className="busca"
          placeholder="Buscar cliente ou número do pedido"
          value={busca}
          onChange={(evento) => setBusca(evento.target.value)}
        />
        {pedidosApi.carregando && <span className="texto-suave">Atualizando...</span>}
      </div>

      {pedidosApi.erro && <p className="aviso-erro">{pedidosApi.erro}</p>}

      <div className="grade-pedidos">
        {pedidos.map((p) => (
          <article key={p.id} className={`pedido-card st-${p.status}`}>
            <div className="pedido-topo">
              <div>
                <h3>{p.clienteNome}</h3>
                <span className="pedido-id">Pedido #{p.id}</span>
              </div>
              <StatusBadge status={p.status} />
            </div>

            <div className="pedido-bolo">
              {p.quantidadeItens} {p.quantidadeItens === 1 ? 'sabonete' : 'sabonetes'}
            </div>

            <div className="pedido-prazo">Criado em {dataHora(p.dataCriacao)}</div>

            <div className="pedido-rodape">
              <span className="pedido-total">{moeda(p.valorTotal)}</span>
              <button type="button" className="btn-secundario" onClick={() => setPedidoAberto(p.id)}>
                Abrir
              </button>
            </div>
          </article>
        ))}

        {!pedidosApi.carregando && pedidos.length === 0 && !pedidosApi.erro && (
          <div className="vazio-cartao">
            <p>{filtroStatus || termo ? 'Nenhum pedido encontrado com esses filtros.' : 'Nenhum pedido ainda.'}</p>
            {!filtroStatus && !termo && (
              <button
                type="button"
                className="btn-primario"
                onClick={() => setNovoAberto(true)}
                disabled={produtosDisponiveis.length === 0}
              >
                + Criar primeiro pedido
              </button>
            )}
          </div>
        )}
      </div>

      {novoAberto && (
        <NovoPedidoModal
          produtos={produtosDisponiveis}
          onFechar={() => setNovoAberto(false)}
          onSalvo={() => {
            setNovoAberto(false);
            atualizarTudo();
          }}
        />
      )}

      {pedidoAberto !== null && (
        <DetalhesPedidoModal
          pedidoId={pedidoAberto}
          onFechar={() => setPedidoAberto(null)}
          onAlterado={atualizarTudo}
        />
      )}
    </section>
  );
}
