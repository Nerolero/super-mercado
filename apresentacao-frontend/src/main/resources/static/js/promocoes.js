// Gerenciar Promoções (William): lista, cria, edita, encerra e mostra o preço final (Decorator).
// Nenhuma regra de negócio aqui: teto da cooperativa, vigência e conflito de promoções são validados no domínio.
(function () {
	const $ = s => document.querySelector(s);
	const esc = fmt.esc;
	const data = v => v ? v.split('-').reverse().join('/') : '—';
	const SELO = { ATIVA: 'ok', ENCERRADA: 'bl' };
	const formulario = $('#formulario');
	const simulador = $('#simulador');
	let aberta = null; // id da promoção em edição; null = nova
	let skus = [];

	function opcoes(select, itens, valor, texto) {
		select.querySelectorAll('option:not([value=""])').forEach(o => o.remove());
		select.insertAdjacentHTML('beforeend', itens.map(i => `<option value="${esc(valor(i))}">${esc(texto(i))}</option>`).join(''));
	}

	async function carregarLotes(select, sku, valor) {
		opcoes(select, [], () => '', () => '');
		if (!sku) return;
		const lotes = await api.obter(`backend/lote/pesquisa?sku=${encodeURIComponent(sku)}`);
		opcoes(select, lotes, l => l.id, l => `${l.numero} · vence ${data(l.validade)} · ${l.quantidade} un`);
		if (valor) select.value = valor;
	}

	async function pesquisar() {
		const promocoes = await api.obter(`backend/promocao/pesquisa?situacao=${$('#f-situacao').value}`);
		$('#promocoes').innerHTML = promocoes.length === 0
			? '<tr><td colspan="7" class="mu">Nenhuma promoção encontrada.</td></tr>'
			: promocoes.map(p => `<tr data-go="${esc(p.id)}"><td>${esc(p.nome)}</td>
<td>${p.alvo === 'LOTE' ? 'Lote' : 'Produto'}</td><td>${esc(p.skuDescricao || p.sku)}</td><td>${esc(p.loteNumero || '—')}</td>
<td>${Number(p.percentual).toLocaleString('pt-BR')}%</td><td>${data(p.inicio)} a ${data(p.fim)}</td>
<td><span class="b ${SELO[p.situacao] || 'in'}">${p.situacao === 'ATIVA' ? 'Ativa' : 'Encerrada'}</span></td></tr>`).join('');
	}

	async function mostrar(promocao, dados) {
		aberta = promocao ? promocao.id : null;
		formulario.reset();
		const p = promocao || { alvo: 'SKU', inicio: dados.hoje, fim: dados.hoje };
		formulario.nome.value = p.nome || '';
		formulario.alvo.value = p.alvo;
		formulario.sku.value = p.sku || '';
		formulario.percentual.value = p.percentual ?? '';
		formulario.inicio.value = p.inicio || '';
		formulario.fim.value = p.fim || '';
		// O alvo não muda depois de criada
		[formulario.alvo, formulario.sku, formulario.lote].forEach(c => c.disabled = promocao !== null);
		$('#campo-lote').hidden = p.alvo !== 'LOTE';
		await carregarLotes(formulario.lote, p.sku, p.lote);
		const encerrada = promocao !== null && promocao.situacao === 'ENCERRADA';
		[formulario.nome, formulario.percentual, formulario.inicio, formulario.fim].forEach(c => c.readOnly = encerrada);
		$('#salvar').hidden = encerrada;
		$('#encerrar').hidden = promocao === null || encerrada;
		$('#f-titulo').textContent = promocao === null ? 'Nova promoção' : `${promocao.nome}${encerrada ? ' (encerrada)' : ''}`;
		$('#lista').hidden = true;
		$('#edicao').hidden = false;
	}

	function voltar() {
		$('#edicao').hidden = true;
		$('#lista').hidden = false;
		pesquisar().catch(() => {});
	}

	async function executar(caminho, corpo, mensagem) {
		try {
			await api.executar(caminho, corpo);
		} catch (_) {
			return; // api.js já mostrou a mensagem do domínio
		}
		api.sucesso(mensagem);
		voltar();
	}

	let dados = null; // teto, alvos e hoje
	$('#filtro').addEventListener('submit', e => { e.preventDefault(); pesquisar().catch(() => {}); });
	$('#nova').addEventListener('click', () => mostrar(null, dados));
	$('#promocoes').addEventListener('click', async e => {
		const linha = e.target.closest('tr[data-go]');
		if (!linha) return;
		mostrar(await api.obter(`backend/promocao/${encodeURIComponent(linha.dataset.go)}/edicao`), dados);
	});
	formulario.alvo.addEventListener('change', () => { $('#campo-lote').hidden = formulario.alvo.value !== 'LOTE'; });
	formulario.sku.addEventListener('change', () => carregarLotes(formulario.lote, formulario.sku.value).catch(() => {}));
	$('#cancelar').addEventListener('click', voltar);
	formulario.addEventListener('submit', e => {
		e.preventDefault();
		const promocao = {
			nome: formulario.nome.value.trim(),
			alvo: formulario.alvo.value,
			sku: formulario.sku.value,
			lote: formulario.alvo.value === 'LOTE' ? formulario.lote.value : null,
			percentual: formulario.percentual.value === '' ? null : Number(formulario.percentual.value),
			inicio: formulario.inicio.value || null,
			fim: formulario.fim.value || null
		};
		if (aberta === null) {
			executar('backend/promocao/criacao', promocao, `Promoção ${promocao.nome} criada`);
		} else {
			executar(`backend/promocao/${encodeURIComponent(aberta)}/salvar`, promocao, `Promoção ${promocao.nome} salva`);
		}
	});
	$('#encerrar').addEventListener('click', () =>
		executar(`backend/promocao/${encodeURIComponent(aberta)}/encerrar`, undefined, 'Promoção encerrada'));

	simulador.sku.addEventListener('change', () => carregarLotes(simulador.lote, simulador.sku.value).catch(() => {}));
	simulador.addEventListener('submit', async e => {
		e.preventDefault();
		const parametros = new URLSearchParams({ sku: simulador.sku.value });
		if (simulador.lote.value) parametros.set('lote', simulador.lote.value);
		if (simulador.dia.value) parametros.set('dia', simulador.dia.value);
		try {
			const preco = await api.obter(`backend/promocao/preco-final?${parametros}`);
			$('#preco-final').innerHTML = `<b>${fmt.dinheiro(preco.valor)}</b> <span class="mu">= ${esc(preco.descricao)}</span>`;
		} catch (_) { /* api.js já mostrou a mensagem */ }
	});

	Promise.all([api.obter('backend/promocao/formulario'), api.obter('backend/sku/pesquisa?situacao=ATIVO')])
		.then(([formularioDados, lista]) => {
			dados = formularioDados;
			skus = lista;
			$('#teto').textContent = `Teto de desconto da cooperativa: ${Number(dados.teto).toLocaleString('pt-BR')}%. Promoção é encerrada, não apagada.`;
			$('#rotulo-desconto').textContent = `Desconto (%, até ${Number(dados.teto).toLocaleString('pt-BR')}%)`;
			simulador.dia.value = dados.hoje;
			[formulario.sku, simulador.sku].forEach(s => opcoes(s, skus, k => k.id, k => `${k.descricao} · ${fmt.dinheiro(k.precoDeVenda)}`));
		})
		.then(pesquisar)
		.catch(() => {});
})();
