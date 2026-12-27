/**
 * MODAL: PRODUZIR SABONETES
 * -------------------------
 * Mostra a receita e confere, linha a linha, se há matéria-prima para a quantidade pedida.
 * Se faltar alguma, o botão fica bloqueado. A conta final é refeita no backend.
 */

import { useState } from 'react';
import Modal from '../Modal.jsx';
import { useApi } from '../../hooks/useApi.js';
import { api } from '../../services/api.js';
import { useNotificacao } from '../../context/NotificacaoContext.jsx';
import '../../styles-materiais.css';

const LIMITE = 1000;

export default function ProducaoModal({ produto, materiais, onFechar, onSalvo }) {
  const notificar = useNotificacao();
  const receita = useApi(`/produtos/${produto.id}/receita`);
  const [quantidade, setQuantidade] = useState('10');
  const [enviando, setEnviando] = useState(false);
  const [erro, setErro] = useState('');

  const itens = receita.dados ?? [];
  const temReceita = itens.length > 0;
  const n = Number(quantidade);
  const quantidadeValida = Number.isInteger(n) && n > 0 && n <= LIMITE;

  const saldoDe = (materialId) =>
    Number(materiais.find((m) => m.id === materialId)?.quantidadeEstoque ?? 0);

  // Para cada linha da receita: quanto a produção precisa e quanto há no estoque.
  const linhas = itens.map((item) => {
    const precisa = quantidadeValida ? item.quantidade * n : 0;
    const tem = saldoDe(item.materialId);
    return { ...item, precisa, tem, falta: precisa > tem };
  });
  const faltando = linhas.some((linha) => linha.falta);

  // O material que acaba primeiro define quantos sabonetes dá para fazer.
  const maximo = temReceita
    ? Math.min(...itens.map((item) => Math.floor(saldoDe(item.materialId) / item.quantidade)))
    : 0;

  const podeProduzir = temReceita && quantidadeValida && !faltando && !enviando;

  async function salvar(evento) {
    evento.preventDefault();
    if (!podeProduzir) return;
    setErro('');
    setEnviando(true);
    try {
      const resultado = await api.post('/producao', { produtoId: produto.id, quantidade: n });
      notificar.sucesso(`${n} un. de ${produto.nome} produzidas. Estoque agora: ${resultado.produto.quantidadeEstoque} un.`);
      onSalvo();
    } catch (e) {
      setErro(e.message);
    } finally {
      setEnviando(false);
    }
  }

  return (
    <Modal titulo={`Produzir: ${produto.nome}`} onFechar={onFechar} largura="sm">
      <form onSubmit={salvar}>
        <label className="campo">
          Quantas unidades produzir? *
          <input
            type="number"
            min="1"
            max={LIMITE}
            step="1"
            value={quantidade}
            onChange={(e) => setQuantidade(e.target.value)}
            autoFocus
            required
          />
        </label>

        {receita.carregando && <p className="texto-suave">Carregando a receita...</p>}
        {receita.erro && <p className="aviso-erro">{receita.erro}</p>}

        {!receita.carregando && !temReceita && !receita.erro && (
          <p className="aviso-erro">
            Este sabonete não tem receita. Cadastre a receita na aba Produtos, no botão Receita.
          </p>
        )}

        {temReceita && (
          <>
            <div className="est-aviso-neutro">
              Com o estoque atual dá para produzir até <strong>{maximo} un.</strong>
            </div>
            <ul className="est-producao-lista">
              {linhas.map((linha) => (
                <li key={linha.materialId} className={linha.falta ? 'est-producao-falta' : 'est-producao-ok'}>
                  {linha.materialNome}: precisa {linha.precisa} {linha.unidade}, tem {linha.tem} {linha.unidade}
                  {linha.falta && ` (faltam ${linha.precisa - linha.tem})`}
                </li>
              ))}
            </ul>
          </>
        )}

        {erro && <p className="aviso-erro">{erro}</p>}

        <div className="modal-acoes">
          <button type="button" className="btn-secundario" onClick={onFechar} disabled={enviando}>
            Cancelar
          </button>
          <button type="submit" className="btn-primario" disabled={!podeProduzir}>
            {enviando ? 'Produzindo...' : 'Produzir'}
          </button>
        </div>
      </form>
    </Modal>
  );
}
