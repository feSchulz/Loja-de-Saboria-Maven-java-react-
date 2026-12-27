/**
 * MODAL: FOTO DO PRODUTO
 * ----------------------
 * Escolhe uma imagem do computador, mostra a prévia e envia para a API.
 * Também permite remover a foto atual.
 *
 * A prévia usa URL.createObjectURL: um endereço temporário para o arquivo local,
 * sem enviar nada. Ele é liberado (revokeObjectURL) quando a prévia muda ou o modal fecha.
 */

import { useEffect, useState } from 'react';
import Modal from '../Modal.jsx';
import { api, enviarFoto, LIMITE_FOTO, urlFoto } from '../../services/api.js';
import { useNotificacao } from '../../context/NotificacaoContext.jsx';
import '../../styles-catalogo.css';

const TIPOS_ACEITOS = ['image/jpeg', 'image/png', 'image/webp'];

export default function FotoModal({ produto, temFoto, versaoFoto, onFechar, onSalvo }) {
  const notificar = useNotificacao();
  const [arquivo, setArquivo] = useState(null);
  const [previa, setPrevia] = useState('');
  const [enviando, setEnviando] = useState(false);
  const [erro, setErro] = useState('');

  // Libera o endereço temporário da prévia anterior.
  useEffect(() => () => previa && URL.revokeObjectURL(previa), [previa]);

  function escolher(evento) {
    const escolhido = evento.target.files?.[0];
    setErro('');
    if (!escolhido) return;
    // Conferência rápida no navegador, só para avisar antes de enviar.
    // A regra de verdade fica no backend, que olha os bytes do arquivo.
    if (!TIPOS_ACEITOS.includes(escolhido.type)) {
      setErro('Use uma foto JPG, PNG ou WEBP.');
      return;
    }
    if (escolhido.size > LIMITE_FOTO) {
      setErro('A foto pode ter no máximo 2 MB.');
      return;
    }
    setArquivo(escolhido);
    setPrevia(URL.createObjectURL(escolhido));
  }

  async function salvar() {
    setEnviando(true);
    setErro('');
    try {
      await enviarFoto(produto.id, arquivo);
      notificar.sucesso(`Foto de ${produto.nome} salva.`);
      onSalvo();
    } catch (e) {
      setErro(e.message);
    } finally {
      setEnviando(false);
    }
  }

  async function remover() {
    setEnviando(true);
    setErro('');
    try {
      await api.delete(`/catalogo/${produto.id}/imagem`);
      notificar.sucesso(`Foto de ${produto.nome} removida.`);
      onSalvo();
    } catch (e) {
      setErro(e.message);
    } finally {
      setEnviando(false);
    }
  }

  const imagemMostrada = previa || (temFoto ? urlFoto(produto.id, versaoFoto) : '');

  return (
    <Modal titulo={`Foto: ${produto.nome}`} onFechar={onFechar} largura="sm">
      <div className="cat-foto-previa">
        {imagemMostrada ? <img src={imagemMostrada} alt={`Foto de ${produto.nome}`} /> : <span>Sem foto</span>}
      </div>

      <label className="campo">
        {temFoto ? 'Trocar a foto' : 'Escolher a foto'}
        <input type="file" accept={TIPOS_ACEITOS.join(',')} onChange={escolher} disabled={enviando} />
      </label>
      <p className="texto-suave">JPG, PNG ou WEBP, até 2 MB. Na vitrine a foto aparece em formato de barra, um pouco mais larga que alta; deixe o sabonete no centro.</p>

      {erro && <p className="aviso-erro">{erro}</p>}

      <div className="modal-acoes">
        {temFoto && !arquivo && (
          <button type="button" className="btn-perigo-suave" onClick={remover} disabled={enviando}>
            Remover foto
          </button>
        )}
        <button type="button" className="btn-secundario" onClick={onFechar} disabled={enviando}>
          Cancelar
        </button>
        <button type="button" className="btn-primario" onClick={salvar} disabled={!arquivo || enviando}>
          {enviando ? 'Enviando...' : 'Salvar foto'}
        </button>
      </div>
    </Modal>
  );
}
