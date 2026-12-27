/**
 * MODAL: MOVIMENTAR ESTOQUE
 * -------------------------
 * Lança uma ENTRADA (chegou produto), uma SAIDA (perda, uso interno) ou um AJUSTE
 * (contagem física: você informa quantas unidades existem e o sistema calcula a diferença).
 *
 * A prévia abaixo mostra o saldo depois da operação. As mesmas regras são conferidas
 * no backend (EstoqueServico), que é a palavra final.
 */

import { useState } from 'react';
import Modal from '../Modal.jsx';
import { api } from '../../services/api.js';
import { useNotificacao } from '../../context/NotificacaoContext.jsx';

const TIPOS = [
  { id: 'ENTRADA', titulo: 'Entrada', ajuda: 'chegou produto' },
  { id: 'SAIDA', titulo: 'Saída', ajuda: 'perda ou uso' },
  { id: 'AJUSTE', titulo: 'Ajuste', ajuda: 'contagem física' },
];

const ROTULO_QUANTIDADE = {
  ENTRADA: 'Quantidade que entrou *',
  SAIDA: 'Quantidade que saiu *',
  AJUSTE: 'Contagem: quantas unidades existem agora *',
};

const EXEMPLO_MOTIVO = {
  ENTRADA: 'Ex.: compra de cera e essência',
  SAIDA: 'Ex.: amostra para cliente, sabonete quebrado',
  AJUSTE: 'Ex.: contagem mensal da prateleira',
};

export default function MovimentacaoModal({ produtos, produtoInicialId, onFechar, onSalvo }) {
  const notificar = useNotificacao();
  const [produtoId, setProdutoId] = useState(produtoInicialId ?? produtos[0]?.id ?? '');
  const [tipo, setTipo] = useState('ENTRADA');
  const [quantidade, setQuantidade] = useState('');
  const [motivo, setMotivo] = useState('');
  const [enviando, setEnviando] = useState(false);
  const [erro, setErro] = useState('');

  const produto = produtos.find((p) => String(p.id) === String(produtoId));
  const atual = Number(produto?.quantidadeEstoque ?? 0);
  const numero = quantidade === '' ? null : Number(quantidade);

  // Variação prevista, espelhando as regras do backend (EstoqueServico.calcularVariacao).
  let variacao = null;
  if (numero !== null && Number.isFinite(numero)) {
    if (tipo === 'ENTRADA') variacao = numero;
    if (tipo === 'SAIDA') variacao = -numero;
    if (tipo === 'AJUSTE') variacao = numero - atual;
  }
  const saldoPrevisto = variacao === null ? null : atual + variacao;

  // Motivo que impede o envio (mostrado em vermelho antes do botão).
  let bloqueio = '';
  if (!produto) bloqueio = 'Escolha um sabonete.';
  else if (saldoPrevisto !== null && saldoPrevisto < 0) bloqueio = `Estoque insuficiente: há ${atual} un.`;
  else if (tipo === 'AJUSTE' && variacao === 0) bloqueio = 'A contagem é igual ao estoque atual. Nada a ajustar.';

  const podeEnviar = !enviando && !bloqueio && quantidade !== '';

  async function salvar(evento) {
    evento.preventDefault();
    if (!podeEnviar) return;
    setErro('');
    setEnviando(true);
    try {
      const movimento = await api.post('/estoque/movimentacoes', {
        produtoId: Number(produtoId),
        tipo,
        quantidade: numero,
        motivo: motivo.trim() || null,
      });
      notificar.sucesso(`${movimento.produtoNome}: saldo agora ${movimento.saldoApos} un.`);
      onSalvo();
    } catch (e) {
      setErro(e.message);
    } finally {
      setEnviando(false);
    }
  }

  return (
    <Modal titulo="Movimentar estoque" onFechar={onFechar} largura="sm">
      <form onSubmit={salvar}>
        <label className="campo">
          Sabonete *
          <select value={produtoId} onChange={(e) => setProdutoId(e.target.value)} required>
            {produtos.map((p) => (
              <option key={p.id} value={p.id}>
                {p.nome} ({p.quantidadeEstoque} un.)
              </option>
            ))}
          </select>
        </label>

        <div className="est-tipos">
          {TIPOS.map((t) => (
            <button
              key={t.id}
              type="button"
              className={`est-tipo-botao${tipo === t.id ? ' ativo' : ''}`}
              onClick={() => setTipo(t.id)}
              aria-pressed={tipo === t.id}
            >
              {t.titulo}
              <small>{t.ajuda}</small>
            </button>
          ))}
        </div>

        <label className="campo">
          {ROTULO_QUANTIDADE[tipo]}
          <input
            type="number"
            min={tipo === 'AJUSTE' ? 0 : 1}
            step="1"
            value={quantidade}
            onChange={(e) => setQuantidade(e.target.value)}
            autoFocus
            required
          />
        </label>

        <label className="campo">
          {tipo === 'AJUSTE' ? 'Motivo *' : 'Motivo (opcional)'}
          <input
            type="text"
            maxLength={200}
            value={motivo}
            onChange={(e) => setMotivo(e.target.value)}
            placeholder={EXEMPLO_MOTIVO[tipo]}
            required={tipo === 'AJUSTE'}
          />
        </label>

        {produto && variacao !== null && (
          <div className="est-previa">
            Estoque atual: {atual} un. → depois: <strong>{saldoPrevisto} un.</strong> ({variacao > 0 ? '+' : ''}
            {variacao} un.)
          </div>
        )}

        {bloqueio && quantidade !== '' && <p className="aviso-erro">{bloqueio}</p>}
        {erro && <p className="aviso-erro">{erro}</p>}

        <div className="modal-acoes">
          <button type="button" className="btn-secundario" onClick={onFechar} disabled={enviando}>
            Cancelar
          </button>
          <button type="submit" className="btn-primario" disabled={!podeEnviar}>
            {enviando ? 'Salvando...' : 'Registrar'}
          </button>
        </div>
      </form>
    </Modal>
  );
}
