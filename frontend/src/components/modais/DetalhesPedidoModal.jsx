/**
 * MODAL: DETALHES DO PEDIDO
 * -------------------------
 * Mostra cliente, itens e total, e os botões que levam o pedido ao próximo status.
 *
 * Os botões só aparecem para mudanças permitidas (PROXIMOS_STATUS espelha a regra
 * do backend). Mesmo assim, o backend confere de novo.
 *
 * Cancelar pede confirmação: é um modal "empilhado" por cima deste.
 */

import { useState } from 'react';
import Modal from '../Modal.jsx';
import ConfirmModal from '../ConfirmModal.jsx';
import StatusBadge from '../StatusBadge.jsx';
import { useApi } from '../../hooks/useApi.js';
import { api, dataHora, moeda, PROXIMOS_STATUS, ROTULO_STATUS } from '../../services/api.js';
import { useNotificacao } from '../../context/NotificacaoContext.jsx';

export default function DetalhesPedidoModal({ pedidoId, onFechar, onAlterado }) {
  const notificar = useNotificacao();
  const detalhe = useApi(`/pedidos/${pedidoId}`);
  const [enviando, setEnviando] = useState(false);
  const [confirmarCancelamento, setConfirmarCancelamento] = useState(false);
  const [erro, setErro] = useState('');
  const pedido = detalhe.dados;

  async function mudarStatus(novoStatus) {
    setEnviando(true);
    setErro('');
    try {
      await api.patch(`/pedidos/${pedidoId}/status`, { status: novoStatus });
      notificar.sucesso(`Pedido #${pedidoId}: ${ROTULO_STATUS[novoStatus]}.`);
      setConfirmarCancelamento(false);
      detalhe.recarregar();
      onAlterado(); // a página atrás atualiza a lista e os números
    } catch (e) {
      setErro(e.message);
      setConfirmarCancelamento(false);
    } finally {
      setEnviando(false);
    }
  }

  const proximos = pedido ? PROXIMOS_STATUS[pedido.status] : [];
  const podeAvancar = proximos.filter((status) => status !== 'CANCELADO');
  const podeCancelar = proximos.includes('CANCELADO');

  return (
    <>
      <Modal titulo={`Pedido #${pedidoId}`} onFechar={onFechar} largura="md" ativo={!confirmarCancelamento}>
        {detalhe.erro && <p className="aviso-erro">{detalhe.erro}</p>}
        {detalhe.carregando && !pedido && <p className="texto-suave">Carregando...</p>}

        {pedido && (
          <>
            <div className="detalhe-topo">
              <StatusBadge status={pedido.status} />
              <span className="texto-suave">Criado em {dataHora(pedido.dataCriacao)}</span>
            </div>

            <dl className="lista-dados">
              <dt>Cliente</dt>
              <dd>{pedido.clienteNome}</dd>
              {pedido.clienteEmail && (
                <>
                  <dt>E-mail</dt>
                  <dd>{pedido.clienteEmail}</dd>
                </>
              )}
            </dl>

            <h4>Itens</h4>
            <ul className="lista-itens">
              {pedido.itens.map((item) => (
                <li key={item.id}>
                  <span>
                    {item.quantidade}× {item.nomeProduto}
                    <span className="texto-suave"> · {moeda(item.precoUnitario)} cada</span>
                  </span>
                  <strong>{moeda(Number(item.precoUnitario) * item.quantidade)}</strong>
                </li>
              ))}
            </ul>
            <p className="total-pedido">
              Total: <strong>{moeda(pedido.valorTotal)}</strong>
            </p>

            {(podeAvancar.length > 0 || podeCancelar) && (
              <>
                <h4>Mudar status</h4>
                <div className="acoes-status">
                  {podeAvancar.map((status) => (
                    <button
                      key={status}
                      type="button"
                      className="btn-primario"
                      onClick={() => mudarStatus(status)}
                      disabled={enviando}
                    >
                      Marcar como {ROTULO_STATUS[status]}
                    </button>
                  ))}
                  {podeCancelar && (
                    <button
                      type="button"
                      className="btn-perigo-suave"
                      onClick={() => setConfirmarCancelamento(true)}
                      disabled={enviando}
                    >
                      Cancelar pedido
                    </button>
                  )}
                </div>
              </>
            )}

            {erro && <p className="aviso-erro">{erro}</p>}
          </>
        )}
      </Modal>

      {confirmarCancelamento && (
        <ConfirmModal
          titulo={`Cancelar o pedido #${pedidoId}?`}
          mensagem="Os sabonetes deste pedido voltam ao estoque. Essa ação não pode ser desfeita."
          textoConfirmar="Sim, cancelar"
          perigo
          enviando={enviando}
          onConfirmar={() => mudarStatus('CANCELADO')}
          onFechar={() => setConfirmarCancelamento(false)}
        />
      )}
    </>
  );
}
