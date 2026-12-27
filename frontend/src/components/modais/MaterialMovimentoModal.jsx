/**
 * MODAL: ENTRADA OU AJUSTE DE MATÉRIA-PRIMA
 * -----------------------------------------
 * ENTRADA: chegou material (compra). AJUSTE: contagem física, você informa quanto existe
 * e o sistema calcula a diferença. O consumo não é lançado aqui: ele vem da produção.
 */

import { useState } from 'react';
import Modal from '../Modal.jsx';
import { api } from '../../services/api.js';
import { useNotificacao } from '../../context/NotificacaoContext.jsx';

const TIPOS = [
  { id: 'ENTRADA', titulo: 'Entrada', ajuda: 'chegou material' },
  { id: 'AJUSTE', titulo: 'Ajuste', ajuda: 'contagem física' },
];

export default function MaterialMovimentoModal({ materiais, materialInicialId, onFechar, onSalvo }) {
  const notificar = useNotificacao();
  const [materialId, setMaterialId] = useState(materialInicialId ?? materiais[0]?.id ?? '');
  const [tipo, setTipo] = useState('ENTRADA');
  const [quantidade, setQuantidade] = useState('');
  const [motivo, setMotivo] = useState('');
  const [enviando, setEnviando] = useState(false);
  const [erro, setErro] = useState('');

  const material = materiais.find((m) => String(m.id) === String(materialId));
  const unidade = material?.unidade ?? '';
  const atual = Number(material?.quantidadeEstoque ?? 0);
  const numero = quantidade === '' ? null : Number(quantidade);

  let variacao = null;
  if (numero !== null && Number.isFinite(numero)) {
    variacao = tipo === 'ENTRADA' ? numero : numero - atual;
  }
  const saldoPrevisto = variacao === null ? null : atual + variacao;

  let bloqueio = '';
  if (!material) bloqueio = 'Escolha uma matéria-prima.';
  else if (tipo === 'AJUSTE' && variacao === 0) bloqueio = 'A contagem é igual ao saldo atual. Nada a ajustar.';

  const podeEnviar = !enviando && !bloqueio && quantidade !== '';

  async function salvar(evento) {
    evento.preventDefault();
    if (!podeEnviar) return;
    setErro('');
    setEnviando(true);
    try {
      const movimento = await api.post(`/materiais/${materialId}/movimentacoes`, {
        tipo,
        quantidade: numero,
        motivo: motivo.trim() || null,
      });
      notificar.sucesso(`${movimento.materialNome}: saldo agora ${movimento.saldoApos} ${movimento.unidade}.`);
      onSalvo();
    } catch (e) {
      setErro(e.message);
    } finally {
      setEnviando(false);
    }
  }

  return (
    <Modal titulo="Entrada ou ajuste de matéria-prima" onFechar={onFechar} largura="sm">
      <form onSubmit={salvar}>
        <label className="campo">
          Matéria-prima *
          <select value={materialId} onChange={(e) => setMaterialId(e.target.value)} required>
            {materiais.map((m) => (
              <option key={m.id} value={m.id}>
                {m.nome} ({m.quantidadeEstoque} {m.unidade})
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
          {tipo === 'ENTRADA' ? `Quantidade que entrou (${unidade}) *` : `Contagem: quanto existe agora (${unidade}) *`}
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
            placeholder={tipo === 'ENTRADA' ? 'Ex.: compra do fornecedor' : 'Ex.: contagem mensal'}
            required={tipo === 'AJUSTE'}
          />
        </label>

        {material && variacao !== null && (
          <div className="est-previa">
            Saldo atual: {atual} {unidade} → depois: <strong>{saldoPrevisto} {unidade}</strong> ({variacao > 0 ? '+' : ''}
            {variacao} {unidade})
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
