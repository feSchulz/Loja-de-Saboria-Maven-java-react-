/**
 * PÁGINA: CATÁLOGO (o que o cliente vê)
 * -------------------------------------
 * Vitrine dos sabonetes ativos: foto, nome, essência, descrição, preço e se está
 * esgotado. Não mostra a quantidade em estoque nem botões de administração.
 *
 * Os dados vêm de /catalogo, que já esconde o número do estoque.
 * A busca e o filtro de essência rodam aqui mesmo, sem nova chamada à API.
 *
 * Visual: cada foto é desenhada como uma barra de sabão (cantos bem arredondados e
 * relevo suave). Sabonete sem foto mostra a inicial "carimbada" na barra.
 */

import { useMemo, useState } from 'react';
import { useApi } from '../hooks/useApi.js';
import { moeda, urlFoto } from '../services/api.js';
import '../styles-catalogo.css';

export default function CatalogoPage() {
  const catalogo = useApi('/catalogo');
  const [busca, setBusca] = useState('');
  const [essencia, setEssencia] = useState('');

  const itens = catalogo.dados ?? [];

  // Lista de essências sem repetir, para os botões de filtro.
  const essencias = useMemo(
    () => [...new Set(itens.map((i) => i.essencia).filter(Boolean))].sort(),
    [itens],
  );

  const termo = busca.trim().toLowerCase();
  const visiveis = itens.filter(
    (i) =>
      (!essencia || i.essencia === essencia) &&
      (!termo || `${i.nome} ${i.descricao ?? ''} ${i.essencia ?? ''}`.toLowerCase().includes(termo)),
  );

  return (
    <section className="cat">
      <header className="cat-abertura">
        <h2>Sabonetes artesanais</h2>
        <p className="subtitulo">Escolha pela essência ou procure pelo nome.</p>
      </header>

      <div className="cat-filtros">
        <div className="cat-essencias" role="group" aria-label="Filtrar por essência">
          <button
            type="button"
            className={essencia === '' ? 'cat-essencia ativa' : 'cat-essencia'}
            aria-pressed={essencia === ''}
            onClick={() => setEssencia('')}
          >
            Todas
          </button>
          {essencias.map((e) => (
            <button
              key={e}
              type="button"
              className={essencia === e ? 'cat-essencia ativa' : 'cat-essencia'}
              aria-pressed={essencia === e}
              onClick={() => setEssencia(e)}
            >
              {e}
            </button>
          ))}
        </div>
        <input
          type="search"
          placeholder="Buscar sabonete"
          aria-label="Buscar sabonete"
          value={busca}
          onChange={(e) => setBusca(e.target.value)}
        />
      </div>

      {catalogo.erro && <p className="aviso-erro">{catalogo.erro}</p>}

      <div className="cat-grade">
        {visiveis.map((item) => (
          <article key={item.id} className={`cat-item${item.disponivel ? '' : ' esgotado'}`}>
            <div className="cat-barra">
              {item.temFoto ? (
                <img src={urlFoto(item.id, item.fotoVersao)} alt={`Foto de ${item.nome}`} loading="lazy" />
              ) : (
                <span className="cat-carimbo" aria-hidden="true">{inicial(item.nome)}</span>
              )}
              {!item.disponivel && <span className="cat-faixa">Esgotado</span>}
            </div>
            <div className="cat-texto">
              {item.essencia && <span className="cat-nota">{item.essencia}</span>}
              <h3>{item.nome}</h3>
              {item.descricao && <p>{item.descricao}</p>}
              <span className="cat-preco">{moeda(item.precoVenda)}</span>
            </div>
          </article>
        ))}
      </div>

      {!catalogo.carregando && visiveis.length === 0 && !catalogo.erro && (
        <p className="cat-vazio">
          {itens.length === 0
            ? 'Ainda não há sabonetes no catálogo. Cadastre o primeiro na aba Produtos.'
            : 'Nenhum sabonete com essa busca. Tente outro nome ou escolha "Todas".'}
        </p>
      )}
    </section>
  );
}

/** Primeira letra do nome sem o "Sabonete de", para o carimbo da barra sem foto. */
function inicial(nome) {
  const curto = nome.replace(/^sabonete\s+(de|da|do)\s+/i, '').trim();
  return (curto[0] ?? '?').toUpperCase();
}
