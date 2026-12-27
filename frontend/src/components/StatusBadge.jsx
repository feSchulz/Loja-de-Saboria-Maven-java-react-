/**
 * ETIQUETA DE STATUS (componente pequeno e reutilizável)
 * ------------------------------------------------------
 * Recebe o status (ex.: "PAGO") e mostra o rótulo com a cor certa.
 * A cor vem da classe CSS "badge-PAGO" (definida em styles.css).
 */

import { ROTULO_STATUS } from '../services/api.js';

export default function StatusBadge({ status }) {
  return <span className={`badge badge-${status}`}>{ROTULO_STATUS[status] ?? status}</span>;
}
