/**
 * NOTIFICAÇÕES (toasts) com Context
 * ---------------------------------
 * Mensagens pequenas no canto da tela ("Pedido criado!", "Erro ao salvar").
 *
 * CONCEITO: Context. Em vez de passar uma função `notificar` por props
 * através de vários componentes (prop drilling), o Provider a disponibiliza
 * para TODA a árvore. Qualquer componente pega com `useNotificacao()`.
 *
 * Uso:
 *   const notificar = useNotificacao();
 *   notificar.sucesso('Salvo!');
 *   notificar.erro('Falhou');
 */

import { createContext, useCallback, useContext, useMemo, useRef, useState } from 'react';

const NotificacaoContext = createContext(null);

const TEMPO_EXIBICAO_MS = 4000; // a mensagem some sozinha depois de 4 segundos

export function NotificacaoProvider({ children }) {
  const [itens, setItens] = useState([]); // lista de mensagens visíveis
  const proximoId = useRef(1);            // useRef guarda um valor SEM re-renderizar

  // useCallback: mantém a mesma função entre renderizações (evita trabalho extra).
  const remover = useCallback((id) => {
    // Usamos a forma "função" (atual => ...) porque o valor atual pode ter mudado.
    setItens((atual) => atual.filter((item) => item.id !== id));
  }, []);

  const mostrar = useCallback(
    (tipo, texto) => {
      const id = proximoId.current;
      proximoId.current += 1;
      setItens((atual) => [...atual, { id, tipo, texto }]);
      setTimeout(() => remover(id), TEMPO_EXIBICAO_MS);
    },
    [remover],
  );

  // useMemo: o objeto só é recriado se as funções mudarem (que nunca mudam aqui).
  const api = useMemo(
    () => ({
      sucesso: (texto) => mostrar('sucesso', texto),
      erro: (texto) => mostrar('erro', texto),
    }),
    [mostrar],
  );

  return (
    <NotificacaoContext.Provider value={api}>
      {children}
      <div className="toasts" aria-live="polite">
        {itens.map((item) => (
          <button
            type="button"
            key={item.id}
            className={`toast toast-${item.tipo}`}
            onClick={() => remover(item.id)} // clicar fecha antes do tempo
          >
            {item.texto}
          </button>
        ))}
      </div>
    </NotificacaoContext.Provider>
  );
}

/** Hook para usar as notificações em qualquer componente filho. */
export function useNotificacao() {
  const contexto = useContext(NotificacaoContext);
  if (!contexto) {
    throw new Error('useNotificacao precisa estar dentro de <NotificacaoProvider>.');
  }
  return contexto;
}
