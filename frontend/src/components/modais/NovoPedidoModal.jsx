/**
 * MODAL: NOVO PEDIDO
 * ------------------
 * Formulário com os dados do cliente e uma linha por sabonete.
 *
 * O formulário mostra o total para ajudar, mas quem manda é o backend: ele confere
 * o estoque e calcula o valor de verdade. Se algo não puder ser feito (ex.: estoque
 * insuficiente), a mensagem da API aparece aqui.
 */

import { useState } from 'react';
import Modal from '../Modal.jsx';
import { api, moeda } from '../../services/api.js';
import { useNotificacao } from '../../context/NotificacaoContext.jsx';

export default function NovoPedidoModal({ produtos, onFechar, onSalvo }) {
  const notificar = useNotificacao();
  const [clienteNome, setClienteNome] = useState('');
  const [clienteEmail, setClienteEmail] = useState('');
  // Cada linha é um sabonete escolhido: { produtoId: string, quantidade: string }
  const [linhas, setLinhas] = useState([{ produtoId: '', quantidade: '1' }]);
  const [enviando, setEnviando] = useState(false);
  const [erro, setErro] = useState('');

  function atualizarLinha(indice, campo, valor) {
    // Forma "função" do setState: recebe o valor atual e devolve o novo.
    setLinhas((atual) => atual.map((linha, i) => (i === indice ? { ...linha, [campo]: valor } : linha)));
  }

  function adicionarLinha() {
    setLinhas((atual) => [...atual, { produtoId: '', quantidade: '1' }]);
  }

  function removerLinha(indice) {
    setLinhas((atual) => atual.filter((_, i) => i !== indice));
  }

  /** Estoque disponível do produto escolhido nesta linha (para limitar a quantidade). */
  function produtoDaLinha(linha) {
    return produtos.find((p) => String(p.id) === linha.produtoId);
  }

  // Total só para mostrar na tela; o valor oficial vem do backend.
  const total = linhas.reduce((soma, linha) => {
    const produto = produtoDaLinha(linha);
    return produto ? soma + Number(produto.precoVenda) * Number(linha.quantidade || 0) : soma;
  }, 0);

  async function salvar(evento) {
    evento.preventDefault();
    setErro('');

    if (!clienteNome.trim()) {
      setErro('Informe o nome do cliente.');
      return;
    }
    // Linhas sem produto escolhido são ignoradas.
    const itens = linhas
      .filter((linha) => linha.produtoId)
      .map((linha) => ({ produtoId: Number(linha.produtoId), quantidade: Number(linha.quantidade) }));
    if (itens.length === 0) {
      setErro('Escolha pelo menos um sabonete.');
      return;
    }

    setEnviando(true);
    try {
      const pedido = await api.post('/pedidos', { clienteNome, clienteEmail, itens });
      notificar.sucesso(`Pedido #${pedido.id} criado para ${pedido.clienteNome}.`);
      onSalvo();
    } catch (e) {
      setErro(e.message);
    } finally {
      setEnviando(false);
    }
  }

  return (
    <Modal titulo="Novo pedido" onFechar={onFechar} largura="md">
      <form onSubmit={salvar}>
        <div className="grade-campos">
          <label className="campo">
            Cliente *
            <input value={clienteNome} onChange={(e) => setClienteNome(e.target.value)} maxLength={120} autoFocus />
          </label>
          <label className="campo">
            E-mail (opcional)
            <input type="email" value={clienteEmail} onChange={(e) => setClienteEmail(e.target.value)} maxLength={160} />
          </label>
        </div>

        <h4>Sabonetes</h4>
        {linhas.map((linha, indice) => {
          const produto = produtoDaLinha(linha);
          return (
            <div key={indice} className="linha-item">
              <select
                value={linha.produtoId}
                onChange={(e) => atualizarLinha(indice, 'produtoId', e.target.value)}
              >
                <option value="">Escolha um sabonete</option>
                {produtos.map((p) => (
                  <option key={p.id} value={p.id}>
                    {p.nome} · {moeda(p.precoVenda)} ({p.quantidadeEstoque} em estoque)
                  </option>
                ))}
              </select>
              <input
                type="number"
                min="1"
                max={produto?.quantidadeEstoque ?? undefined}
                value={linha.quantidade}
                onChange={(e) => atualizarLinha(indice, 'quantidade', e.target.value)}
                aria-label="Quantidade"
              />
              <button
                type="button"
                className="btn-icone"
                onClick={() => removerLinha(indice)}
                disabled={linhas.length === 1}
                aria-label="Remover esta linha"
              >
                ✕
              </button>
            </div>
          );
        })}
        <button type="button" className="btn-secundario" onClick={adicionarLinha}>
          + Adicionar sabonete
        </button>

        <p className="resumo-total">
          Total estimado: <strong>{moeda(total)}</strong>
        </p>

        {erro && <p className="aviso-erro">{erro}</p>}

        <div className="modal-acoes">
          <button type="button" className="btn-secundario" onClick={onFechar} disabled={enviando}>
            Cancelar
          </button>
          <button type="submit" className="btn-primario" disabled={enviando}>
            {enviando ? 'Salvando...' : 'Criar pedido'}
          </button>
        </div>
      </form>
    </Modal>
  );
}
