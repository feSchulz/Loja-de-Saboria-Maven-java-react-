/**
 * HOOK useApi (buscar dados da API)
 * ---------------------------------
 * Hook = função que começa com "use" e pode usar outros hooks (useState, useEffect).
 * Serve para reaproveitar a lógica "buscar, guardar, mostrar erro, recarregar"
 * que antes estava copiada em cada página.
 *
 * Retorna: { dados, carregando, erro, recarregar }
 *
 * O `caminho` faz parte da chave: se mudar (ex.: trocou o filtro da lista),
 * o hook busca de novo sozinho.
 */

import { useCallback, useEffect, useState } from 'react';
import { api } from '../services/api.js';

export function useApi(caminho) {
  const [dados, setDados] = useState(null);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState('');
  const [versao, setVersao] = useState(0); // mudar este número força uma nova busca

  useEffect(() => {
    if (!caminho) return undefined;

    // "cancelado" evita um problema clássico: se o usuário trocar de filtro depressa,
    // a resposta ANTIGA pode chegar depois da nova e sobrescrever a tela.
    // A limpeza do effect marca a busca antiga como cancelada.
    let cancelado = false;
    setCarregando(true);

    api
      .get(caminho)
      .then((resposta) => {
        if (cancelado) return;
        setDados(resposta);
        setErro('');
      })
      .catch((e) => {
        if (!cancelado) setErro(e.message);
      })
      .finally(() => {
        if (!cancelado) setCarregando(false);
      });

    return () => {
      cancelado = true;
    };
  }, [caminho, versao]);

  // useCallback: `recarregar` mantém a mesma identidade entre renderizações.
  const recarregar = useCallback(() => setVersao((v) => v + 1), []);

  return { dados, carregando, erro, recarregar };
}
