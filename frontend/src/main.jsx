/**
 * PONTO DE ENTRADA DO REACT
 * -------------------------
 * Aqui o React "liga" o componente raiz <App /> dentro da <div id="root">
 * do index.html.
 *
 * `StrictMode` é um modo de desenvolvimento que avisa sobre problemas
 * comuns (ex.: efeitos que rodam duas vezes). Não altera a produção.
 */

import React from 'react';
import ReactDOM from 'react-dom/client';
import App from './App.jsx';
import './styles.css';

ReactDOM.createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>,
);
