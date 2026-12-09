// Gerenciar Lotes: lista os lotes do SKU (situação calculada no backend) e marca a ordem FEFO
// devolvida pela OrdemDeSaida do domínio. Controle de Inventário: no detalhe, ajuste e baixa por perda do lote
// e a lista das suas movimentações. Nenhuma regra de negócio aqui: as recusas vêm do domínio.
(function () {
	const $ = s => document.querySelector(s);
	const esc = s => String(s).replace(/[&<>"]/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]));
	const data = iso => iso.split('-').reverse().join('/');
	const SELO = { ATIVO: 'ok', VENCIDO: 'ba', ESGOTADO: 'bl', EM_QUARENTENA: 'wa', DEVOLVIDO: 'in', DESCARTADO: 're' };
	let lotes = [];
	let ordem = [];
	let aberto = null; // lote mostrado no detalhe

	async function pesquisar(sku) {
		const parametro = encodeURIComponent(sku);
		[lotes, ordem] = await Promise.all([
			api.obter(`backend/lote/pesquisa?sku=${parametro}`),
			api.obter(`backend/lote/ordem-de-saida?sku=${parametro}`)
		]);
		desenhar();
	}

	function posicao(lote) {
		const i = ordem.findIndex(o => o.id === lote.id);
		return i < 0 ? '—' : `${i + 1}º`;
	}

	function desenhar() {
		$('#lotes').innerHTML = lotes.length === 0
			? '<tr><td colspan="5" class="mu">Nenhum lote para este SKU.</td></tr>'
			: lotes.map(l => `<tr data-go="${esc(l.id)}"><td>${posicao(l)}</td><td>${esc(l.numero)}</td>
<td>${l.quantidade}</td><td>${data(l.validade)}</td><td><span class="b ${SELO[l.situacao] || 'in'}">${esc(l.situacao)}</span></td></tr>`).join('');
	}

	async function detalhar(id) {
		const l = lotes.find(x => x.id === id);
		if (!l) return;
		aberto = l;
		$('#d-titulo').innerHTML = `${esc(l.numero)} <span class="b ${SELO[l.situacao] || 'in'}">${esc(l.situacao)}</span>`;
		$('#d-quantidade').textContent = l.quantidade;
		$('#d-validade').textContent = data(l.validade);
		$('#d-ordem').textContent = posicao(l);
		$('#d-sku').textContent = l.sku;
		$('#lista').hidden = true;
		$('#detalhe').hidden = false;
		const movimentacoes = await api.obter(`backend/lote/${encodeURIComponent(id)}/movimentacoes`);
		$('#movimentacoes').innerHTML = movimentacoes.length === 0
			? '<tr><td colspan="4" class="mu">Nenhuma movimentação.</td></tr>'
			: movimentacoes.map((m, i) => `<tr><td>${i + 1}</td><td>${esc(m.tipo)}</td><td>${m.quantidade}</td>
<td>${m.motivo ? esc(m.motivo) : '—'}</td></tr>`).join('');
	}

	// Um formulário por vez dentro da máscara
	function abrir(form) {
		document.querySelectorAll('#mask > form').forEach(f => { f.hidden = f !== form; });
		form.reset();
		$('#mask').hidden = false;
	}

	function fechar() {
		$('#mask').hidden = true;
	}

	$('#filtro').addEventListener('submit', e => {
		e.preventDefault();
		pesquisar($('#sku').value.trim()).catch(() => {});
	});
	$('#lotes').addEventListener('click', e => {
		const linha = e.target.closest('tr[data-go]');
		if (linha) detalhar(linha.dataset.go).catch(() => {});
	});
	$('#fechar').addEventListener('click', () => { $('#detalhe').hidden = true; $('#lista').hidden = false; });

	const formulario = $('#formulario');
	$('#novo').addEventListener('click', () => {
		abrir(formulario);
		formulario.sku.value = $('#sku').value.trim();
	});
	document.querySelectorAll('#mask .cancelar').forEach(b => b.addEventListener('click', fechar));
	formulario.addEventListener('submit', async e => {
		e.preventDefault();
		const lote = {
			sku: formulario.sku.value.trim(),
			numero: formulario.numero.value.trim(),
			validade: formulario.validade.value,
			quantidade: Number(formulario.quantidade.value)
		};
		try {
			await api.executar('backend/lote/registrar', lote);
		} catch (_) {
			return; // api.js já mostrou a mensagem do domínio
		}
		fechar();
		api.sucesso(`Lote ${lote.numero} cadastrado`);
		$('#sku').value = lote.sku;
		pesquisar(lote.sku).catch(() => {});
	});

	// Controle de Inventário: ajuste e baixa por perda do lote aberto no detalhe
	const ajuste = $('#f-ajuste');
	const baixa = $('#f-baixa');

	async function movimentar(acao, corpo, mensagem) {
		const id = aberto.id;
		try {
			await api.executar(`backend/lote/${encodeURIComponent(id)}/${acao}`, corpo);
		} catch (_) {
			return; // api.js já mostrou a mensagem do domínio
		}
		fechar();
		api.sucesso(mensagem);
		await pesquisar(aberto.sku);
		await detalhar(id);
	}

	$('#ajustar').addEventListener('click', () => abrir(ajuste));
	ajuste.addEventListener('submit', e => {
		e.preventDefault();
		movimentar('ajustar-quantidade', { quantidade: Number(ajuste.quantidade.value) },
			`Quantidade do lote ${aberto.numero} ajustada`).catch(() => {});
	});

	$('#baixar').addEventListener('click', async () => {
		if (baixa.motivo.options.length === 1) {
			const formulario = await api.obter('backend/lote/baixa-por-perda');
			baixa.motivo.insertAdjacentHTML('beforeend',
				formulario.motivos.map(m => `<option value="${esc(m)}">${esc(m)}</option>`).join(''));
		}
		abrir(baixa);
	});
	baixa.addEventListener('submit', e => {
		e.preventDefault();
		movimentar('baixar-por-perda',
			{ quantidade: Number(baixa.quantidade.value), motivo: baixa.motivo.value || null },
			`Baixa por perda registrada no lote ${aberto.numero}`).catch(() => {});
	});
})();
