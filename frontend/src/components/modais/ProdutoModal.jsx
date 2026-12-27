/**
 * MODAL: PRODUTO (criar ou editar um sabonete)
 * --------------------------------------------
 * Se receber `produto`, é edição (PUT). Se não, é cadastro (POST).
 *
 * O estoque atual não é editado aqui: ele muda pelo botão "+ Entrada" e pelos pedidos.
 * Na criação, informamos o estoque inicial.
 */

import { useState } from 'react';
import Modal from '../Modal.jsx';
import { api } from '../../services/api.js';
import { useNotificacao } from '../../context/NotificacaoContext.jsx';

export default function ProdutoModal({ produto, onFechar, onSalvo }) {
  const editando = Boolean(produto);
  const notificar = useNotificacao();

  // Os campos começam com o valor do produto (edição) ou vazios (cadastro).
  // Números ficam como texto no formulário e viram número só na hora de enviar.
  const [nome, setNome] = useState(produto?.nome ?? '');
  const [descricao, setDescricao] = useState(produto?.descricao ?? '');
  const [essencia, setEssencia] = useState(produto?.essencia ?? '');
  const [precoVenda, setPrecoVenda] = useState(produto ? String(produto.precoVenda) : '');
  const [quantidadeEstoque, setQuantidadeEstoque] = useState('0');
  const [estoqueMinimo, setEstoqueMinimo] = useState(produto ? String(produto.estoqueMinimo) : '10');
  const [enviando, setEnviando] = useState(false);
  const [erro, setErro] = useState('');

  async function salvar(evento) {
    evento.preventDefault();
    setErro('');

    const corpo = {
      nome,
      descricao,
      essencia,
      precoVenda: Number(precoVenda.replace(',', '.')),
      estoqueMinimo: Number(estoqueMinimo),
    };
    if (!editando) {
      corpo.quantidadeEstoque = Number(quantidadeEstoque);
    }

    setEnviando(true);
    try {
      if (editando) {
        await api.put(`/produtos/${produto.id}`, corpo);
        notificar.sucesso(`${nome} atualizado.`);
      } else {
        await api.post('/produtos', corpo);
        notificar.sucesso(`${nome} cadastrado.`);
      }
      onSalvo();
    } catch (e) {
      setErro(e.message);
    } finally {
      setEnviando(false);
    }
  }

  return (
    <Modal titulo={editando ? `Editar ${produto.nome}` : 'Novo sabonete'} onFechar={onFechar} largura="md">
      <form onSubmit={salvar}>
        <div className="grade-campos">
          <label className="campo">
            Nome *
            <input value={nome} onChange={(e) => setNome(e.target.value)} maxLength={120} autoFocus />
          </label>
          <label className="campo">
            Essência
            <input value={essencia} onChange={(e) => setEssencia(e.target.value)} maxLength={80} placeholder="ex.: lavanda" />
          </label>
          <label className="campo">
            Preço de venda (R$) *
            <input
              type="number"
              step="0.01"
              min="0.01"
              value={precoVenda}
              onChange={(e) => setPrecoVenda(e.target.value)}
            />
          </label>
          <label className="campo">
            Estoque mínimo (alerta)
            <input type="number" min="0" value={estoqueMinimo} onChange={(e) => setEstoqueMinimo(e.target.value)} />
          </label>
          {!editando && (
            <label className="campo">
              Estoque inicial
              <input type="number" min="0" value={quantidadeEstoque} onChange={(e) => setQuantidadeEstoque(e.target.value)} />
            </label>
          )}
        </div>

        <label className="campo">
          Descrição
          <textarea rows={3} value={descricao} onChange={(e) => setDescricao(e.target.value)} maxLength={500} />
        </label>

        {erro && <p className="aviso-erro">{erro}</p>}

        <div className="modal-acoes">
          <button type="button" className="btn-secundario" onClick={onFechar} disabled={enviando}>
            Cancelar
          </button>
          <button type="submit" className="btn-primario" disabled={enviando}>
            {enviando ? 'Salvando...' : 'Salvar'}
          </button>
        </div>
      </form>
    </Modal>
  );
}
