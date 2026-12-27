/**
 * MODAL: NOVA MATÉRIA-PRIMA
 * -------------------------
 * Cadastra glicerina, óleo essencial, manteiga, embalagem... O estoque inicial
 * entra como uma ENTRADA no histórico, igual aos produtos prontos.
 */

import { useState } from 'react';
import Modal from '../Modal.jsx';
import { api } from '../../services/api.js';
import { useNotificacao } from '../../context/NotificacaoContext.jsx';

export default function MaterialModal({ onFechar, onSalvo }) {
  const notificar = useNotificacao();
  const [nome, setNome] = useState('');
  const [unidade, setUnidade] = useState('g');
  const [estoqueInicial, setEstoqueInicial] = useState('0');
  const [minimo, setMinimo] = useState('0');
  const [enviando, setEnviando] = useState(false);
  const [erro, setErro] = useState('');

  async function salvar(evento) {
    evento.preventDefault();
    setErro('');
    setEnviando(true);
    try {
      const criado = await api.post('/materiais', {
        nome,
        unidade,
        quantidadeEstoque: Number(estoqueInicial),
        estoqueMinimo: Number(minimo),
      });
      notificar.sucesso(`${criado.nome} cadastrada.`);
      onSalvo();
    } catch (e) {
      setErro(e.message);
    } finally {
      setEnviando(false);
    }
  }

  return (
    <Modal titulo="Nova matéria-prima" onFechar={onFechar} largura="sm">
      <form onSubmit={salvar}>
        <label className="campo">
          Nome *
          <input type="text" maxLength={120} value={nome} onChange={(e) => setNome(e.target.value)} placeholder="Ex.: Óleo essencial de mel" autoFocus required />
        </label>

        <div className="grade-campos">
          <label className="campo">
            Unidade *
            <select value={unidade} onChange={(e) => setUnidade(e.target.value)}>
              <option value="g">gramas (g)</option>
              <option value="ml">mililitros (ml)</option>
              <option value="un">unidades (un)</option>
            </select>
          </label>
          <label className="campo">
            Estoque inicial
            <input type="number" min="0" step="1" value={estoqueInicial} onChange={(e) => setEstoqueInicial(e.target.value)} />
          </label>
        </div>

        <label className="campo">
          Estoque mínimo (alerta de reposição)
          <input type="number" min="0" step="1" value={minimo} onChange={(e) => setMinimo(e.target.value)} />
        </label>

        {erro && <p className="aviso-erro">{erro}</p>}

        <div className="modal-acoes">
          <button type="button" className="btn-secundario" onClick={onFechar} disabled={enviando}>
            Cancelar
          </button>
          <button type="submit" className="btn-primario" disabled={enviando}>
            {enviando ? 'Salvando...' : 'Cadastrar'}
          </button>
        </div>
      </form>
    </Modal>
  );
}
