// Gerenciar Lotes: lista os lotes do SKU (situação calculada no backend) e marca a ordem FEFO
// devolvida pela OrdemDeSaida do domínio. Nenhuma regra de negócio aqui: as recusas vêm do domínio.
(function () {
	const $ = s => document.querySelector(s);
	const esc = s => String(s).replace(/[&<>"]/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]));
	const data = iso => iso.split('-').reverse().join('/');
	const SELO = { ATIVO: 'ok', VENCIDO: 'ba', ESGOTADO: 'bl' };
	let lotes = [];
	let ordem = [];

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

	function detalhar(id) {
		const l = lotes.find(x => x.id === id);
		if (!l) return;
		$('#d-titulo').innerHTML = `${esc(l.numero)} <span class="b ${SELO[l.situacao] || 'in'}">${esc(l.situacao)}</span>`;
		$('#d-quantidade').textContent = l.quantidade;
		$('#d-validade').textContent = data(l.validade);
		$('#d-ordem').textContent = posicao(l);
		$('#d-sku').textContent = l.sku;
		$('#lista').hidden = true;
		$('#detalhe').hidden = false;
	}

	$('#filtro').addEventListener('submit', e => {
		e.preventDefault();
		pesquisar($('#sku').value.trim()).catch(() => {});
	});
	$('#lotes').addEventListener('click', e => {
		const linha = e.target.closest('tr[data-go]');
		if (linha) detalhar(linha.dataset.go);
	});
	$('#fechar').addEventListener('click', () => { $('#detalhe').hidden = true; $('#lista').hidden = false; });

	const formulario = $('#formulario');
	$('#novo').addEventListener('click', () => {
		formulario.reset();
		formulario.sku.value = $('#sku').value.trim();
		$('#mask').hidden = false;
	});
	$('#cancelar').addEventListener('click', () => { $('#mask').hidden = true; });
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
		$('#mask').hidden = true;
		api.sucesso(`Lote ${lote.numero} cadastrado`);
		$('#sku').value = lote.sku;
		pesquisar(lote.sku).catch(() => {});
	});
})();
