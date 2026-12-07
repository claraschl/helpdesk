// Funções compartilhadas pelas duas telas.

const NOMES_STATUS = {
  ABERTO: 'Aberto',
  EM_ANDAMENTO: 'Em andamento',
  RESOLVIDO: 'Resolvido',
  FECHADO: 'Fechado'
};
const NOMES_PRIORIDADE = { BAIXA: 'Baixa', MEDIA: 'Média', ALTA: 'Alta', CRITICA: 'Crítica' };

class ApiError extends Error {
  constructor(status, mensagem) {
    super(mensagem);
    this.status = status;
  }
}

/**
 * Chama a API e devolve o JSON. Em caso de erro, lança ApiError com uma mensagem
 * pronta para mostrar ao usuário (a API devolve { erro, campos }).
 */
async function api(url, { method = 'GET', body, headers = {} } = {}) {
  const opcoes = { method, headers: { ...headers }, credentials: 'same-origin' };
  if (body !== undefined) {
    opcoes.headers['Content-Type'] = 'application/json';
    opcoes.body = JSON.stringify(body);
  }
  let resposta;
  try {
    resposta = await fetch(url, opcoes);
  } catch {
    throw new ApiError(0, 'Sem conexão com o servidor. Verifique sua internet e tente de novo.');
  }
  let dados = null;
  if (resposta.status !== 204) {
    try { dados = await resposta.json(); } catch { /* resposta sem corpo */ }
  }
  if (!resposta.ok) {
    let mensagem = (dados && dados.erro) || 'Algo deu errado. Tente novamente.';
    if (dados && dados.campos) mensagem = Object.values(dados.campos).join(' ');
    throw new ApiError(resposta.status, mensagem);
  }
  return dados;
}

/**
 * Cria um elemento HTML. Todo texto entra por textContent (nunca innerHTML),
 * então o que o usuário digita jamais é interpretado como código (proteção contra XSS).
 */
function el(tag, props = {}, ...filhos) {
  const e = document.createElement(tag);
  for (const [chave, valor] of Object.entries(props)) {
    if (valor === false || valor == null) continue;
    if (chave === 'class') e.className = valor;
    else if (chave === 'text') e.textContent = valor;
    else if (chave.startsWith('on')) e.addEventListener(chave.slice(2), valor);
    else e.setAttribute(chave, valor === true ? '' : valor);
  }
  for (const filho of filhos.flat()) if (filho != null) e.append(filho);
  return e;
}

function formatarData(iso) {
  if (!iso) return '';
  return new Date(iso).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' });
}

function badgePrioridade(p) {
  return el('span', { class: `badge p-${p}`, text: NOMES_PRIORIDADE[p] || p });
}

function badgeStatus(s) {
  return el('span', { class: `badge s s-${s}`, text: NOMES_STATUS[s] || s });
}

let temporizadorToast;
function aviso(texto, erro = false) {
  const t = document.getElementById('toast');
  if (!t) return;
  t.textContent = texto;
  t.className = 'show' + (erro ? ' erro' : '');
  clearTimeout(temporizadorToast);
  temporizadorToast = setTimeout(() => { t.className = ''; }, 3200);
}

/**
 * Desenha as mensagens do chat.
 * `lado` diz quem é "eu" nesta tela ('USUARIO' ou 'SUPORTE'): minhas mensagens vão à direita.
 */
function desenharChat(container, mensagens, lado, forcarFim = false) {
  const estavaNoFim =
    container.scrollHeight - container.scrollTop - container.clientHeight < 70;
  container.textContent = '';
  if (mensagens.length === 0) {
    container.append(el('div', { class: 'chat-vazio', text: 'Nenhuma mensagem ainda. Escreva a primeira abaixo.' }));
  }
  for (const m of mensagens) {
    const minha = m.autor === lado;
    const rotulo = m.autor === 'SUPORTE' ? `${m.nomeAutor} (suporte)` : m.nomeAutor;
    container.append(
      el('div', { class: 'msg' + (minha ? ' minha' : '') },
        el('div', { class: 'msg-autor', text: rotulo }),
        el('div', { class: 'msg-texto', text: m.texto }),
        el('div', { class: 'msg-hora', text: formatarData(m.criadoEm) })
      )
    );
  }
  if (forcarFim || estavaNoFim) container.scrollTop = container.scrollHeight;
}

/** Identifica se o chat mudou (para não redesenhar à toa a cada atualização automática). */
function assinaturaChat(mensagens) {
  const ultima = mensagens.length ? mensagens[mensagens.length - 1].id : 0;
  return `${mensagens.length}:${ultima}`;
}

/** Enter envia; Shift+Enter quebra a linha. */
function enviarComEnter(textarea, formulario) {
  textarea.addEventListener('keydown', (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      formulario.requestSubmit();
    }
  });
}
