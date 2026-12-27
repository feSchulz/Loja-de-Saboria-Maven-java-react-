/**
 * MODAL: RECEITA DO SABONETE
 * --------------------------
 * Lista as matérias-primas de UMA unidade do sabonete e a quantidade de cada uma.
 * Ao salvar, a receita inteira é trocada pela que está na tela.
 */

import { useEffect, useState } from 'react';
import Modal from '../Modal.jsx';
import { useApi } from '../../hooks/useApi.js';
import { api } from '../../services/api.js';
import { useNotificacao } from '../../context/NotificacaoContext.jsx';
import '../../styles-materiais.css';

export default function ReceitaModal({ produto, materiais, onFechar, onSalvo }) {
  const notificar = useNotificacao();
  const receita = useApi(`/produtos/${produto.id}/receita`);
  // Linhas editáveis. Começam como null até a receita carregar.
  const [linhas, setLinhas] = useState(null);
  const [enviando, setEnviando] = useState(false);
  const [erro, setErro] = useState('');

  useEffect(() => {
    if (receita.dados && linhas === null) {
      setLinhas(receita.dados.map((item) => ({
        materialId: String(item.materialId),
        quantidade: String(item.quantidade),
      })));
    }
  }, [receita.dados, linhas]);

  const unidadeDe = (materialId) =>
    materiais.find((m) => String(m.id) === String(materialId))?.unidade ?? '';

  function atualizar(indice, campo, valor) {
    setLinhas((atuais) => atuais.map((linha, i) => (i === indice ? { ...linha, [campo]: valor } : linha)));
  }

  function remover(indice) {
    setLinhas((atuais) => atuais.filter((_, i) => i !== indice));
  }

  function adicionar() {
    setLinhas((atuais) => [...atuais, { materialId: '', quantidade: '' }]);
  }

  async function salvar(evento) {
    evento.preventDefault();
    setErro('');

    // Confere as linhas antes de mandar para a API.
    const corpo = [];
    for (const linha of linhas ?? []) {
      if (!linha.materialId) {
        setErro('Escolha a matéria-prima de cada linha, ou remova a linha.');
        return;
      }
      const quantidade = Number(linha.quantidade);
      if (!Number.isInteger(quantidade) || quantidade <= 0) {
        setErro('A quantidade de cada linha precisa ser um número inteiro maior que zero.');
        return;
      }
      corpo.push({ materialId: Number(linha.materialId), quantidade });
    }

    setEnviando(true);
    try {
      await api.put(`/produtos/${produto.id}/receita`, corpo);
      notificar.sucesso(`Receita de ${produto.nome} salva.`);
      onSalvo();
    } catch (e) {
      setErro(e.message);
    } finally {
      setEnviando(false);
    }
  }

  return (
    <Modal titulo={`Receita: ${produto.nome}`} onFechar={onFechar} largura="sm">
      <form onSubmit={salvar}>
        <p className="texto-suave">Quanto de cada matéria-prima entra em 1 unidade deste sabonete.</p>

        {receita.carregando && linhas === null && <p className="texto-suave">Carregando...</p>}
        {receita.erro && <p className="aviso-erro">{receita.erro}</p>}

        {(linhas ?? []).map((linha, indice) => (
          <div key={indice} className="est-receita-linha">
            <select value={linha.materialId} onChange={(e) => atualizar(indice, 'materialId', e.target.value)}>
              <option value="">Escolha...</option>
              {materiais.map((m) => (
                <option key={m.id} value={m.id}>
                  {m.nome}
                </option>
              ))}
            </select>
            <div className="est-receita-quantidade">
              <input
                type="number"
                min="1"
                step="1"
                placeholder="qtd"
                value={linha.quantidade}
                onChange={(e) => atualizar(indice, 'quantidade', e.target.value)}
              />
              <span className="est-receita-unidade">{unidadeDe(linha.materialId)}</span>
            </div>
            <button type="button" className="btn-perigo-suave" onClick={() => remover(indice)}>
              Remover
            </button>
          </div>
        ))}

        {linhas !== null && linhas.length === 0 && (
          <p className="est-vazio">Nenhuma matéria-prima nesta receita ainda.</p>
        )}

        <button type="button" className="btn-secundario" onClick={adicionar} disabled={linhas === null}>
          + Adicionar matéria-prima
        </button>

        {erro && <p className="aviso-erro">{erro}</p>}

        <div className="modal-acoes">
          <button type="button" className="btn-secundario" onClick={onFechar} disabled={enviando}>
            Cancelar
          </button>
          <button type="submit" className="btn-primario" disabled={enviando || linhas === null}>
            {enviando ? 'Salvando...' : 'Salvar receita'}
          </button>
        </div>
      </form>
    </Modal>
  );
}
