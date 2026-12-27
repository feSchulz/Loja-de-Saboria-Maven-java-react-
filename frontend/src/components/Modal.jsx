/**
 * MODAL (janela sobreposta)
 * -------------------------
 * Um modal é uma caixa que aparece por cima da página, com fundo escurecido.
 * Usamos para formulários de cadastro, detalhes e confirmações.
 *
 * Este componente cuida do que todo modal precisa:
 *  - fechar com a tecla ESC;
 *  - fechar ao clicar no fundo escuro (fora da caixa);
 *  - travar o scroll da página enquanto estiver aberto;
 *  - ter título e botão de fechar.
 *
 * `children` é o conteúdo: qualquer JSX que você passar entre <Modal> e </Modal>.
 */

import { useEffect } from 'react';

/**
 * @param {object} props
 * @param {string} props.titulo          texto do cabeçalho
 * @param {() => void} props.onFechar    função chamada para fechar
 * @param {'sm'|'md'|'lg'} [props.largura] tamanho da caixa
 * @param {boolean} [props.ativo]        false quando há outro modal por cima (evita fechar os dois com ESC)
 */
export default function Modal({ titulo, onFechar, largura = 'md', ativo = true, children }) {
  // useEffect com "limpeza": a função devolvida roda quando o modal fecha
  // (ou quando `ativo` muda). Assim removemos o ouvinte de teclado e o bloqueio de scroll.
  useEffect(() => {
    if (!ativo) return undefined;

    function aoPressionarTecla(evento) {
      if (evento.key === 'Escape') onFechar();
    }

    document.addEventListener('keydown', aoPressionarTecla);
    const overflowAnterior = document.body.style.overflow;
    document.body.style.overflow = 'hidden'; // trava o scroll da página de fundo

    return () => {
      document.removeEventListener('keydown', aoPressionarTecla);
      document.body.style.overflow = overflowAnterior;
    };
  }, [ativo, onFechar]);

  // Clique no fundo escuro fecha. Clique dentro da caixa NÃO fecha:
  // comparamos o alvo do clique (target) com o próprio fundo (currentTarget).
  function aoClicarNoFundo(evento) {
    if (evento.target === evento.currentTarget) onFechar();
  }

  return (
    <div className="modal-fundo" onClick={aoClicarNoFundo}>
      <div
        className={`modal modal-${largura}`}
        role="dialog"          // diz ao leitor de tela que é um diálogo
        aria-modal="true"
        aria-label={titulo}
      >
        <header className="modal-cabecalho">
          <h3>{titulo}</h3>
          <button type="button" className="btn-icone" onClick={onFechar} aria-label="Fechar">
            ✕
          </button>
        </header>
        <div className="modal-corpo">{children}</div>
      </div>
    </div>
  );
}
