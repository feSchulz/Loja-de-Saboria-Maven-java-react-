/**
 * MODAL: ENTRADA DE ESTOQUE
 * -------------------------
 * Registra a chegada de sabonetes prontos. Soma a quantidade ao estoque atual.
 * Quem faz a soma é o banco (UPDATE ... SET quantidade = quantidade + ?), então
 * dois lançamentos ao mesmo tempo não se perdem.
 */

import { useState } from 'react';
import Modal from '../Modal.jsx';
import { api } from '../../services/api.js';
import { useNotificacao } from '../../context/NotificacaoContext.jsx';

export default function EntradaEstoqueModal({ produto, onFechar, onSalvo }) {
  const notificar = useNotificacao();
  const [quantidade, setQuantidade] = useState('');
  const [enviando, setEnviando] = useState(false);
  const [erro, setErro] = useState('');

  async function salvar(evento) {
    evento.preventDefault();
    setErro('');
    setEnviando(true);
    try {
      const atualizado = await api.post(`/produtos/${produto.id}/estoque`, { quantidade: Number(quantidade) });
      notificar.sucesso(`Estoque de ${produto.nome}: agora ${atualizado.quantidadeEstoque} un.`);
      onSalvo();
    } catch (e) {
      setErro(e.message);
    } finally {
      setEnviando(false);
    }
  }

  return (
    <Modal titulo={`Entrada de estoque: ${produto.nome}`} onFechar={onFechar} largura="sm">
      <form onSubmit={salvar}>
        <p className="texto-suave">Estoque atual: {produto.quantidadeEstoque} un.</p>
        <label className="campo">
          Quantidade que entrou *
          <input
            type="number"
            min="1"
            value={quantidade}
            onChange={(e) => setQuantidade(e.target.value)}
            autoFocus
            required
          />
        </label>

        {erro && <p className="aviso-erro">{erro}</p>}

        <div className="modal-acoes">
          <button type="button" className="btn-secundario" onClick={onFechar} disabled={enviando}>
            Cancelar
          </button>
          <button type="submit" className="btn-primario" disabled={enviando}>
            {enviando ? 'Salvando...' : 'Registrar entrada'}
          </button>
        </div>
      </form>
    </Modal>
  );
}
