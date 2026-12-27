/**
 * CONFIRMAÇÃO (substitui o window.confirm do navegador)
 * ----------------------------------------------------
 * Pergunta "tem certeza?" antes de uma ação que não dá para desfazer
 * facilmente (excluir, cancelar). Usa o nosso Modal, então fica no visual do site.
 *
 * `perigo` deixa o botão de confirmar vermelho.
 */

import Modal from './Modal.jsx';

export default function ConfirmModal({
  titulo,
  mensagem,
  textoConfirmar = 'Confirmar',
  perigo = false,
  enviando = false,
  onConfirmar,
  onFechar,
}) {
  return (
    <Modal titulo={titulo} onFechar={onFechar} largura="sm">
      <p>{mensagem}</p>
      <div className="modal-acoes">
        <button type="button" className="btn-secundario" onClick={onFechar} disabled={enviando}>
          Cancelar
        </button>
        <button
          type="button"
          className={perigo ? 'btn-perigo' : 'btn-primario'}
          onClick={onConfirmar}
          disabled={enviando}
        >
          {enviando ? 'Aguarde...' : textoConfirmar}
        </button>
      </div>
    </Modal>
  );
}
