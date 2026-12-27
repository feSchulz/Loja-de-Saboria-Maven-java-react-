/**
 * PÁGINA: ESTOQUE
 * ---------------
 * Quatro partes, cada uma com a sua fonte de dados:
 *   1. Números do topo ........ /estoque/resumo
 *   2. Sabonetes (produtos) ... /produtos (nível, Produzir e Movimentar)
 *   3. Matérias-primas ........ /materiais (nível, cadastro e entrada ou ajuste)
 *   4. Histórico .............. /estoque/movimentacoes (com filtros)
 *
 * Quando algo é salvo, as fontes são recarregadas, porque o saldo muda em várias delas.
 * A página guarda só O QUE ESTÁ ABERTO (estado `modal`), e cada modal recebe o que precisa.
 */

import { useState } from 'react';
import { useApi } from '../hooks/useApi.js';
import MovimentacaoModal from '../components/modais/MovimentacaoModal.jsx';
import ProducaoModal from '../components/modais/ProducaoModal.jsx';
import MaterialModal from '../components/modais/MaterialModal.jsx';
import MaterialMovimentoModal from '../components/modais/MaterialMovimentoModal.jsx';
import { dataHora, estoqueBaixo, moeda, nivelEstoque } from '../services/api.js';
import '../styles-estoque.css';
import '../styles-materiais.css';

const ROTULO_TIPO = { ENTRADA: 'Entrada', SAIDA: 'Saída', AJUSTE: 'Ajuste', DEVOLUCAO: 'Devolução' };

/** Monta o caminho do histórico com os filtros. Filtro vazio não entra na URL. */
function caminhoHistorico(produtoId, tipo) {
  const params = new URLSearchParams();
  if (produtoId) params.set('produtoId', produtoId);
  if (tipo) params.set('tipo', tipo);
  const texto = params.toString();
  return `/estoque/movimentacoes${texto ? `?${texto}` : ''}`;
}

/** Situação (sabonete ou matéria-prima), para o selo ao lado do nome. */
function situacao(item) {
  if (Number(item.quantidadeEstoque) === 0) return { texto: 'Zerado', classe: 'est-selo-zero' };
  if (estoqueBaixo(item)) return { texto: 'Repor', classe: 'est-selo-baixo' };
  return { texto: 'OK', classe: 'est-selo-ok' };
}

export default function EstoquePage() {
  const resumo = useApi('/estoque/resumo');
  const produtos = useApi('/produtos');
  const materiais = useApi('/materiais');

  const [produtoFiltro, setProdutoFiltro] = useState('');
  const [tipoFiltro, setTipoFiltro] = useState('');
  // Trocar um filtro muda o caminho, e o useApi busca de novo sozinho.
  const historico = useApi(caminhoHistorico(produtoFiltro, tipoFiltro));

  // Modal aberto: null (fechado) ou um objeto com o tipo e o que ele precisa.
  const [modal, setModal] = useState(null);

  const listaProdutos = produtos.dados ?? [];
  const listaMateriais = materiais.dados ?? [];
  const numeros = resumo.dados;
  const movimentos = historico.dados ?? [];

  function aoSalvar() {
    setModal(null);
    resumo.recarregar();
    produtos.recarregar();
    materiais.recarregar();
    historico.recarregar();
  }

  return (
    <section>
      <div className="cabecalho-pagina">
        <div>
          <h2>Estoque</h2>
          <p className="subtitulo">Sabonetes prontos, matérias-primas, produção e histórico</p>
        </div>
        <button type="button" className="btn-primario" onClick={() => setModal({ tipo: 'movimentar', produtoId: null })}>
          + Movimentar estoque
        </button>
      </div>

      {resumo.erro && <p className="aviso-erro">{resumo.erro}</p>}

      <div className="est-kpis">
        <div className="est-kpi">
          <div className="est-kpi-valor">{numeros?.unidadesEmEstoque ?? '-'}</div>
          <div className="est-kpi-rotulo">sabonetes prontos</div>
        </div>
        <div className="est-kpi">
          <div className="est-kpi-valor">{numeros ? moeda(numeros.valorEmEstoque) : '-'}</div>
          <div className="est-kpi-rotulo">valor de venda do estoque</div>
        </div>
        <div className={`est-kpi${numeros?.produtosComEstoqueBaixo ? ' alerta' : ''}`}>
          <div className="est-kpi-valor">{numeros?.produtosComEstoqueBaixo ?? '-'}</div>
          <div className="est-kpi-rotulo">sabonetes para repor</div>
        </div>
        <div className={`est-kpi${numeros?.produtosZerados ? ' perigo' : ''}`}>
          <div className="est-kpi-valor">{numeros?.produtosZerados ?? '-'}</div>
          <div className="est-kpi-rotulo">sabonetes zerados</div>
        </div>
      </div>

      <div className="est-duas-colunas">
        {/* Coluna da esquerda: sabonetes e matérias-primas */}
        <div className="est-coluna">
          <div className="est-cartao">
            <h3>Sabonetes prontos</h3>
            {produtos.erro && <p className="aviso-erro">{produtos.erro}</p>}

            {listaProdutos.map((produto) => {
              const sit = situacao(produto);
              return (
                <div key={produto.id} className="est-linha">
                  <div>
                    <div className="est-linha-nome">
                      {produto.nome}
                      <span className={`est-selo ${sit.classe}`}>{sit.texto}</span>
                    </div>
                    <div className="est-linha-detalhe">
                      {produto.quantidadeEstoque} un. · mínimo {produto.estoqueMinimo} un.
                    </div>
                    <div className={`barra${estoqueBaixo(produto) ? ' barra-alerta' : ''}`}>
                      <div className="barra-preenchimento" style={{ width: `${nivelEstoque(produto)}%` }} />
                    </div>
                  </div>
                  <div className="est-linha-acao est-acoes">
                    <button type="button" className="btn-primario-suave" onClick={() => setModal({ tipo: 'producao', produto })}>
                      Produzir
                    </button>
                    <button type="button" className="btn-secundario" onClick={() => setModal({ tipo: 'movimentar', produtoId: produto.id })}>
                      Movimentar
                    </button>
                  </div>
                </div>
              );
            })}

            {!produtos.carregando && listaProdutos.length === 0 && !produtos.erro && (
              <p className="est-vazio">Nenhum sabonete ativo. Cadastre um na aba Produtos.</p>
            )}
          </div>

          <div className="est-cartao">
            <div className="est-cabecalho-cartao">
              <h3>Matérias-primas</h3>
              <button type="button" className="btn-secundario" onClick={() => setModal({ tipo: 'material-novo' })}>
                + Nova
              </button>
            </div>
            {materiais.erro && <p className="aviso-erro">{materiais.erro}</p>}

            {listaMateriais.map((material) => {
              const sit = situacao(material);
              return (
                <div key={material.id} className="est-linha">
                  <div>
                    <div className="est-linha-nome">
                      {material.nome}
                      <span className={`est-selo ${sit.classe}`}>{sit.texto}</span>
                    </div>
                    <div className="est-linha-detalhe">
                      {material.quantidadeEstoque} {material.unidade} · mínimo {material.estoqueMinimo} {material.unidade}
                    </div>
                    <div className={`barra${estoqueBaixo(material) ? ' barra-alerta' : ''}`}>
                      <div className="barra-preenchimento" style={{ width: `${nivelEstoque(material)}%` }} />
                    </div>
                  </div>
                  <div className="est-linha-acao">
                    <button
                      type="button"
                      className="btn-primario-suave"
                      onClick={() => setModal({ tipo: 'material-movimento', materialId: material.id })}
                    >
                      Entrada / ajuste
                    </button>
                  </div>
                </div>
              );
            })}

            {!materiais.carregando && listaMateriais.length === 0 && !materiais.erro && (
              <p className="est-vazio">Nenhuma matéria-prima cadastrada. Clique em "+ Nova".</p>
            )}
          </div>
        </div>

        {/* Coluna da direita: histórico com filtros */}
        <div className="est-cartao">
          <h3>Histórico de sabonetes</h3>
          <div className="est-filtros">
            <select value={produtoFiltro} onChange={(e) => setProdutoFiltro(e.target.value)}>
              <option value="">Todos os sabonetes</option>
              {listaProdutos.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.nome}
                </option>
              ))}
            </select>
            <select value={tipoFiltro} onChange={(e) => setTipoFiltro(e.target.value)}>
              <option value="">Todos os tipos</option>
              <option value="ENTRADA">Entradas</option>
              <option value="SAIDA">Saídas</option>
              <option value="AJUSTE">Ajustes</option>
              <option value="DEVOLUCAO">Devoluções</option>
            </select>
          </div>

          {historico.erro && <p className="aviso-erro">{historico.erro}</p>}

          {movimentos.map((m) => (
            <div key={m.id} className="est-mov">
              <div className="est-mov-data">{dataHora(m.dataHora)}</div>
              <div>
                <div className="est-mov-produto">
                  {m.produtoNome}
                  <span className={`est-tipo est-tipo-${m.tipo}`}>{ROTULO_TIPO[m.tipo]}</span>
                </div>
                {m.motivo && <div className="est-mov-motivo">{m.motivo}</div>}
              </div>
              <div>
                <div className={`est-mov-variacao ${m.variacao > 0 ? 'pos' : 'neg'}`}>
                  {m.variacao > 0 ? `+${m.variacao}` : m.variacao}
                </div>
                <div className="est-mov-saldo">saldo {m.saldoApos}</div>
              </div>
            </div>
          ))}

          {!historico.carregando && movimentos.length === 0 && !historico.erro && (
            <p className="est-vazio">Nenhuma movimentação com esses filtros.</p>
          )}
        </div>
      </div>

      {modal?.tipo === 'movimentar' && (
        <MovimentacaoModal
          produtos={listaProdutos}
          produtoInicialId={modal.produtoId}
          onFechar={() => setModal(null)}
          onSalvo={aoSalvar}
        />
      )}

      {modal?.tipo === 'producao' && (
        <ProducaoModal
          produto={modal.produto}
          materiais={listaMateriais}
          onFechar={() => setModal(null)}
          onSalvo={aoSalvar}
        />
      )}

      {modal?.tipo === 'material-novo' && (
        <MaterialModal onFechar={() => setModal(null)} onSalvo={aoSalvar} />
      )}

      {modal?.tipo === 'material-movimento' && (
        <MaterialMovimentoModal
          materiais={listaMateriais}
          materialInicialId={modal.materialId}
          onFechar={() => setModal(null)}
          onSalvo={aoSalvar}
        />
      )}
    </section>
  );
}
