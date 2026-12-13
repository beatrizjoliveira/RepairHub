// Interface simples: usa a própria API REST com HTTP Basic.
// A credencial fica só na memória da página (some ao atualizar ou sair).
let credencial = null;

const $ = (seletor) => document.querySelector(seletor);
const dinheiro = (v) => Number(v).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });

function criar(tag, texto, classe) {
  const el = document.createElement(tag);
  if (texto !== undefined) el.textContent = texto; // textContent evita injeção de HTML
  if (classe) el.className = classe;
  return el;
}

function avisar(texto, erro = false) {
  const aviso = $('#aviso');
  aviso.textContent = texto;
  aviso.className = erro ? 'erro' : '';
  aviso.hidden = !texto;
}

async function api(metodo, rota, corpo) {
  const cabecalhos = { Authorization: 'Basic ' + credencial };
  if (corpo) cabecalhos['Content-Type'] = 'application/json';
  const resposta = await fetch(rota, {
    method: metodo,
    headers: cabecalhos,
    body: corpo ? JSON.stringify(corpo) : undefined,
    credentials: 'omit' // evita a janela de login do navegador
  });
  if (resposta.ok) return resposta.status === 204 ? null : resposta.json();
  const dados = await resposta.json().catch(() => ({}));
  const padrao = {
    401: 'Usuário ou senha incorretos.',
    403: 'Seu usuário não tem permissão para esta ação.',
    400: 'Confira os dados informados.'
  };
  throw new Error(dados.mensagem || padrao[resposta.status] || 'Erro ' + resposta.status);
}

async function tentar(acao) {
  avisar('');
  try {
    await acao();
  } catch (erro) {
    avisar(erro.message, true);
  }
}

// Bloqueia o botão enquanto envia, para não cadastrar duas vezes
function aoEnviar(seletor, acao) {
  $(seletor).addEventListener('submit', async (evento) => {
    evento.preventDefault();
    const botao = evento.submitter || evento.target.querySelector('button:not([type=button])');
    botao.disabled = true;
    await tentar(() => acao(evento.target));
    botao.disabled = false;
  });
}

function filtrarClientes() {
  const termo = $('#busca').value.trim().toLowerCase();
  [...$('#listaClientes').children].forEach((linha) => {
    const [, nome] = [...linha.children].map((c) => c.textContent.toLowerCase());
    linha.hidden = !nome.includes(termo);
  });
}

// Edição das condições (PUT), permitida só para orçamento pendente
function formularioDeEdicao(o) {
  const caixa = criar('details');
  const form = criar('form', undefined, 'grade edicao');
  [['prazoEntregaDias', 'Prazo (dias)', 'number'], ['garantiaDias', 'Garantia (dias)', 'number'],
    ['tecnico', 'Técnico', 'text'], ['observacoes', 'Observações', 'text']].forEach(([nome, rotulo, tipo]) => {
    const campo = criar('input');
    Object.assign(campo, { name: nome, type: tipo, value: o[nome] });
    if (tipo === 'number') Object.assign(campo, { min: 0, max: 3650, step: 1, required: true });
    else campo.maxLength = 255;
    const label = criar('label', rotulo);
    label.append(campo);
    form.append(label);
  });
  form.append(criar('button', 'Salvar alterações'));
  form.addEventListener('submit', async (evento) => {
    evento.preventDefault();
    const botao = form.querySelector('button');
    botao.disabled = true;
    await tentar(async () => {
      const dados = Object.fromEntries(new FormData(form));
      dados.prazoEntregaDias = Number(dados.prazoEntregaDias);
      dados.garantiaDias = Number(dados.garantiaDias);
      await api('PUT', '/api/orcamentos/' + o.id, dados);
      await carregarOrcamentos();
      avisar('Orçamento atualizado.');
    });
    botao.disabled = false;
  });
  caixa.append(criar('summary', 'Editar condições'), form);
  return caixa;
}

let clienteEmEdicao = null; // null = cadastro novo

function editarCliente(c) {
  clienteEmEdicao = c.id;
  const form = $('#formCliente');
  ['nome', 'telefone', 'email'].forEach((campo) => { form.elements[campo].value = c[campo]; });
  $('#tituloCliente').textContent = 'Editar cliente ' + c.id;
  $('#salvarCliente').textContent = 'Salvar alterações';
  $('#cancelarCliente').hidden = false;
  form.elements.nome.focus();
}

function limparFormularioDeCliente() {
  clienteEmEdicao = null;
  $('#formCliente').reset();
  $('#tituloCliente').textContent = 'Cadastrar cliente';
  $('#salvarCliente').textContent = 'Cadastrar';
  $('#cancelarCliente').hidden = true;
}

async function carregarClientes() {
  const clientes = await api('GET', '/api/clientes');
  $('#listaClientes').replaceChildren(...clientes.map((c) => {
    const linha = criar('tr');
    [c.id, c.nome, c.telefone, c.email].forEach((v) => linha.append(criar('td', v)));
    const celula = criar('td');
    const acoes = criar('div', undefined, 'acoes');
    acoes.append(botaoDeAcao('Editar', 'secundario', async () => editarCliente(c)),
      botaoDeAcao('Excluir', 'perigo', async () => {
        if (!confirm('Excluir o cliente ' + c.nome + '?')) return;
        await api('DELETE', '/api/clientes/' + c.id);
        limparFormularioDeCliente();
        await carregarClientes();
        avisar('Cliente excluído.');
      }));
    celula.append(acoes);
    linha.append(celula);
    return linha;
  }));
  filtrarClientes();
  const escolhido = $('#selecaoCliente').value; // não perde a seleção ao recarregar
  const opcoes = clientes.map((c) => new Option(c.nome + ' (ID ' + c.id + ')', c.id));
  $('#selecaoCliente').replaceChildren(
    new Option(clientes.length ? 'Selecione' : 'Cadastre um cliente primeiro', ''), ...opcoes);
  $('#selecaoCliente').value = escolhido;
}

function botaoDeAcao(texto, classe, acao) {
  const botao = criar('button', texto, classe);
  botao.type = 'button';
  botao.addEventListener('click', async () => {
    botao.disabled = true;
    await tentar(acao);
    botao.disabled = false;
  });
  return botao;
}

function cartaoDoOrcamento(o) {
  const cartao = criar('article', undefined, 'cartao');
  const titulo = criar('h3', 'Orçamento ' + o.id + ' - ' + o.cliente.nome + ' ');
  titulo.append(criar('span', o.status, 'selo ' + o.status));
  const itens = criar('ul');
  o.itens.forEach((i) => itens.append(criar('li', i.descricao + ': ' + dinheiro(i.custo))));
  const acoes = criar('div', undefined, 'acoes');
  const mudar = (status) => async () => {
    await api('PATCH', '/api/orcamentos/' + o.id + '/status', { status });
    await carregarOrcamentos();
  };
  if (o.status === 'PENDENTE') {
    acoes.append(botaoDeAcao('Aprovar', '', mudar('APROVADO')),
      botaoDeAcao('Recusar', 'secundario', mudar('RECUSADO')));
  }
  acoes.append(botaoDeAcao('Excluir', 'perigo', async () => {
    if (!confirm('Excluir o orçamento ' + o.id + '?')) return;
    await api('DELETE', '/api/orcamentos/' + o.id);
    await carregarOrcamentos();
  }));
  cartao.append(titulo,
    criar('div', o.aparelho.sistemaOperacional + ' / ' + o.aparelho.armazenamento
      + ' - ' + o.aparelho.defeitoRelatado),
    itens,
    criar('p', 'Subtotal: ' + dinheiro(o.subtotal) + ' | Desconto: ' + dinheiro(o.desconto)
      + ' | Total: ' + dinheiro(o.total)),
    criar('p', 'Válido até: ' + o.validadeAte.split('-').reverse().join('/')
      + ' | Prazo: ' + o.prazoEntregaDias + ' dias | Garantia: ' + o.garantiaDias + ' dias'),
    criar('p', 'Técnico: ' + (o.tecnico || 'não informado')
      + ' | Observações: ' + (o.observacoes || 'nenhuma')),
    acoes);
  if (o.status === 'PENDENTE') cartao.append(formularioDeEdicao(o));
  return cartao;
}

async function carregarOrcamentos() {
  const todos = await api('GET', '/api/orcamentos');
  const status = $('#filtroStatus').value;
  const lista = todos.filter((o) => !status || o.status === status);
  $('#listaOrcamentos').replaceChildren(...(lista.length
    ? lista.map(cartaoDoOrcamento)
    : [criar('p', 'Nenhum orçamento encontrado.')]));
}

function mostrarAba(nome) {
  document.querySelectorAll('section').forEach((s) => { s.hidden = s.id !== nome; });
  document.querySelectorAll('nav button').forEach((b) => b.classList.toggle('ativa', b.dataset.aba === nome));
}

function adicionarServico() {
  const item = $('#modeloItem').content.firstElementChild.cloneNode(true);
  item.querySelector('.tirar').addEventListener('click', () => {
    if ($('#itens').children.length > 1) item.remove();
  });
  $('#itens').append(item);
}

aoEnviar('#login', async (form) => {
  const texto = form.login.value + ':' + form.senha.value;
  credencial = btoa(String.fromCharCode(...new TextEncoder().encode(texto)));
  await carregarClientes();
  form.reset();
  form.hidden = true;
  $('#sistema').hidden = false;
  $('#sair').hidden = false;
});

aoEnviar('#formCliente', async (form) => {
  const editando = clienteEmEdicao !== null;
  await api(editando ? 'PUT' : 'POST', '/api/clientes' + (editando ? '/' + clienteEmEdicao : ''),
    Object.fromEntries(new FormData(form)));
  limparFormularioDeCliente();
  await carregarClientes();
  avisar(editando ? 'Cliente atualizado.' : 'Cliente cadastrado.');
});

aoEnviar('#formOrcamento', async (form) => {
  const campos = Object.fromEntries(new FormData(form));
  await api('POST', '/api/orcamentos', {
    clienteId: Number(campos.clienteId),
    aparelho: {
      sistemaOperacional: campos.sistemaOperacional,
      armazenamento: campos.armazenamento,
      imei: campos.imei,
      defeitoRelatado: campos.defeito
    },
    itens: [...$('#itens').children].map((item) => ({
      descricao: item.querySelector('.descricao').value,
      preco: Number(item.querySelector('.preco').value),
      adicionais: [...item.querySelectorAll('input:checked')].map((c) => c.value)
    })),
    desconto: campos.desconto
  });
  form.reset();
  $('#itens').replaceChildren();
  adicionarServico();
  mostrarAba('orcamentos');
  await carregarOrcamentos();
  avisar('Orçamento criado.');
});

document.querySelectorAll('nav button').forEach((botao) => botao.addEventListener('click', () => {
  mostrarAba(botao.dataset.aba);
  tentar(botao.dataset.aba === 'orcamentos' ? carregarOrcamentos : carregarClientes);
}));
$('#busca').addEventListener('input', filtrarClientes);
$('#filtroStatus').addEventListener('change', () => tentar(carregarOrcamentos));
$('#cancelarCliente').addEventListener('click', limparFormularioDeCliente);
$('#maisServico').addEventListener('click', adicionarServico);
$('#sair').addEventListener('click', () => location.reload());
adicionarServico();
