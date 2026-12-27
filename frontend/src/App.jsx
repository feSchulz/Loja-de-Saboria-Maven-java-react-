/**
 * COMPONENTE RAIZ (App)
 * ---------------------
 * Monta o cabeçalho com as abas e mostra a página da aba escolhida.
 *
 * A lista ABAS é "dados": para criar uma aba nova, acrescente uma linha aqui.
 * O estado `abaAtiva` diz qual página aparece. Trocar a aba só muda esse valor.
 */

import { Fragment, useState } from 'react';
import { NotificacaoProvider } from './context/NotificacaoContext.jsx';
import PainelPage from './pages/PainelPage.jsx';
import PedidosPage from './pages/PedidosPage.jsx';
import ProdutosPage from './pages/ProdutosPage.jsx';
import EstoquePage from './pages/EstoquePage.jsx';
import CatalogoPage from './pages/CatalogoPage.jsx';

// `grupo` separa a vitrine (o que o cliente vê) da gestão da loja; o menu desenha um divisor entre eles.
const ABAS = [
  { id: 'catalogo', titulo: 'Catálogo', grupo: 'vitrine', Componente: CatalogoPage },
  { id: 'painel', titulo: 'Painel', grupo: 'gestao', Componente: PainelPage },
  { id: 'pedidos', titulo: 'Pedidos', grupo: 'gestao', Componente: PedidosPage },
  { id: 'produtos', titulo: 'Produtos', grupo: 'gestao', Componente: ProdutosPage },
  { id: 'estoque', titulo: 'Estoque', grupo: 'gestao', Componente: EstoquePage },
];

export default function App() {
  const [abaAtiva, setAbaAtiva] = useState('catalogo');
  const Pagina = ABAS.find((aba) => aba.id === abaAtiva).Componente;

  return (
    // NotificacaoProvider deixa os toasts disponíveis para todas as páginas.
    <NotificacaoProvider>
      <header className="cabecalho">
        <div className="marca">Loja de Saboaria</div>
        <nav aria-label="Seções da loja">
          {ABAS.map((aba, i) => (
            <Fragment key={aba.id}>
              {i > 0 && aba.grupo !== ABAS[i - 1].grupo && <span className="nav-divisor" aria-hidden="true" />}
              <button
                type="button"
                className={aba.id === abaAtiva ? 'aba ativa' : 'aba'}
                aria-current={aba.id === abaAtiva ? 'page' : undefined}
                onClick={() => setAbaAtiva(aba.id)}
              >
                {aba.titulo}
              </button>
            </Fragment>
          ))}
        </nav>
      </header>

      <main>
        <Pagina />
      </main>
    </NotificacaoProvider>
  );
}
