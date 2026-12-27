/**
 * PÁGINA: PRODUTOS (sabonetes)
 * ----------------------------
 * Cartões com preço, essência, nível de estoque e ações.
 * A página guarda só O QUE ESTÁ ABERTO (estado `modal`). Cada modal recebe
 * o que precisa por props e avisa quando algo mudou (onSalvo / onFechar).
 */

import { useState } from 'react';
import { useApi } from '../hooks/useApi.js';
import ProdutoModal from '../components/modais/ProdutoModal.jsx';
import EntradaEstoqueModal from '../components/modais/EntradaEstoqueModal.jsx';
import ReceitaModal from '../components/modais/ReceitaModal.jsx';
import FotoModal from '../components/modais/FotoModal.jsx';
import ConfirmModal from '../components/ConfirmModal.jsx';
import { api, estoqueBaixo, moeda, nivelEstoque, urlFoto } from '../services/api.js';
import { useNotificacao } from '../context/NotificacaoContext.jsx';
import '../styles-catalogo.css';

export default function ProdutosPage() {
  const produtosApi = useApi('/produtos');
  // Matérias-primas, para montar a receita de cada sabonete.
  const materiaisApi = useApi('/materiais');
  // O catálogo diz quais sabonetes têm foto e a versão de cada foto.
  const catalogoApi = useApi('/catalogo');
  const notificar = useNotificacao();

  // Map: id do sabonete -> versão da foto (só para quem tem foto).
  const versoesFoto = new Map(
    (catalogoApi.dados ?? []).filter((i) => i.temFoto).map((i) => [i.id, i.fotoVersao]),
  );

  // Modal aberto: null | { tipo: 'novo' } | { tipo: 'editar' | 'entrada' | 'receita' | 'foto' | 'desativar', produto }
  const [modal, setModal] = useState(null);
  const [enviando, setEnviando] = useState(false);

  const lista = produtosApi.dados ?? [];

  async function desativar() {
    setEnviando(true);
    try {
      await api.delete(`/produtos/${modal.produto.id}`);
      notificar.sucesso(`${modal.produto.nome} foi removido da loja.`);
      setModal(null);
      produtosApi.recarregar();
    } catch (erro) {
      notificar.erro(erro.message);
    } finally {
      setEnviando(false);
    }
  }

  function aoSalvar() {
    setModal(null);
    produtosApi.recarregar();
    catalogoApi.recarregar();
  }

  return (
    <section>
      <div className="cabecalho-pagina">
        <div>
          <h2>Produtos</h2>
          <p className="subtitulo">{lista.length} {lista.length === 1 ? 'sabonete' : 'sabonetes'} no catálogo</p>
        </div>
        <button type="button" className="btn-primario" onClick={() => setModal({ tipo: 'novo' })}>
          + Novo produto
        </button>
      </div>

      {produtosApi.erro && <p className="aviso-erro">{produtosApi.erro}</p>}

      <div className="grade-produtos">
        {lista.map((produto) => (
          <article key={produto.id} className="produto-card">
            <div className="produto-foto">
              {versoesFoto.has(produto.id) ? (
                <img src={urlFoto(produto.id, versoesFoto.get(produto.id))} alt={`Foto de ${produto.nome}`} />
              ) : (
                <span>Sem foto</span>
              )}
            </div>

            <div className="produto-topo">
              <h3>{produto.nome}</h3>
              <span className="preco">{moeda(produto.precoVenda)}</span>
            </div>

            {produto.essencia && <div className="chips"><span className="chip-essencia">🌿 {produto.essencia}</span></div>}
            {produto.descricao && <p className="texto-suave">{produto.descricao}</p>}

            <div>
              <div className="rotulo-secao">
                Estoque: {produto.quantidadeEstoque} un.
                {estoqueBaixo(produto) && <span className="badge badge-atrasado">Repor</span>}
              </div>
              <div className={`barra${estoqueBaixo(produto) ? ' barra-alerta' : ''}`}>
                <div className="barra-preenchimento" style={{ width: `${nivelEstoque(produto)}%` }} />
              </div>
              <div className="texto-suave">mínimo {produto.estoqueMinimo} un.</div>
            </div>

            <div className="produto-acoes">
              <button type="button" className="btn-primario-suave" onClick={() => setModal({ tipo: 'entrada', produto })}>
                + Entrada
              </button>
              <button type="button" className="btn-secundario" onClick={() => setModal({ tipo: 'editar', produto })}>
                Editar
              </button>
              <button type="button" className="btn-secundario" onClick={() => setModal({ tipo: 'receita', produto })}>
                Receita
              </button>
              <button type="button" className="btn-secundario" onClick={() => setModal({ tipo: 'foto', produto })}>
                Foto
              </button>
              <button type="button" className="btn-perigo-suave" onClick={() => setModal({ tipo: 'desativar', produto })}>
                Remover
              </button>
            </div>
          </article>
        ))}

        {!produtosApi.carregando && lista.length === 0 && !produtosApi.erro && (
          <div className="vazio-cartao">
            <p>Nenhum sabonete cadastrado ainda.</p>
            <button type="button" className="btn-primario" onClick={() => setModal({ tipo: 'novo' })}>
              + Cadastrar o primeiro sabonete
            </button>
          </div>
        )}
      </div>

      {(modal?.tipo === 'novo' || modal?.tipo === 'editar') && (
        <ProdutoModal
          produto={modal.tipo === 'editar' ? modal.produto : null}
          onFechar={() => setModal(null)}
          onSalvo={aoSalvar}
        />
      )}

      {modal?.tipo === 'entrada' && (
        <EntradaEstoqueModal
          produto={modal.produto}
          onFechar={() => setModal(null)}
          onSalvo={aoSalvar}
        />
      )}

      {modal?.tipo === 'receita' && (
        <ReceitaModal
          produto={modal.produto}
          materiais={materiaisApi.dados ?? []}
          onFechar={() => setModal(null)}
          onSalvo={aoSalvar}
        />
      )}

      {modal?.tipo === 'foto' && (
        <FotoModal
          produto={modal.produto}
          temFoto={versoesFoto.has(modal.produto.id)}
          versaoFoto={versoesFoto.get(modal.produto.id)}
          onFechar={() => setModal(null)}
          onSalvo={aoSalvar}
        />
      )}

      {modal?.tipo === 'desativar' && (
        <ConfirmModal
          titulo={`Remover ${modal.produto.nome}?`}
          mensagem="O sabonete sai do catálogo, mas os pedidos antigos continuam registrados."
          textoConfirmar="Remover"
          perigo
          enviando={enviando}
          onConfirmar={desativar}
          onFechar={() => setModal(null)}
        />
      )}
    </section>
  );
}
