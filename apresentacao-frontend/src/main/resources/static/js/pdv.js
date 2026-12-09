// PDV Frente de Caixa (Tomás). Usa backend/venda/*.
(function () {
	const $ = s => document.querySelector(s);
	let venda = null;
	let forma = null;

	// GTINs de exemplo (com dígito verificador válido): cadastre-os em Produtos e registre lotes para vender.
	$('#exemplos').textContent = 'GTINs de exemplo (cadastre em Produtos): 7890000000017 leite · 7890000000024 arroz · '
		+ '7890000000031 feijão · 7890000000048 café · 7890000000055 iogurte';

	function mostrar() {
		const aberta = venda && venda.situacao === 'ABERTA';
		$('#sem-venda').hidden = aberta;
		$('#com-venda').hidden = !aberta;
		$('#titulo').textContent = aberta ? `Venda ${venda.id} · aberta às ${fmt.dataHora(venda.abertura).slice(11)}` : 'Caixa livre';
		if (!aberta) return;
		const unidades = venda.itens.reduce((s, i) => s + i.quantidade, 0);
		$('#resumo-total').textContent = `Total da venda ${venda.id} · ${unidades} un`;
		$('#total').textContent = fmt.dinheiro(venda.total);
		$('#itens').innerHTML = fmt.tabela(['Produto', 'Lote (FEFO)', 'Qtd', 'Preço final', 'Subtotal', ''],
			venda.itens.map((i, indice) => `<tr><td>${fmt.esc(i.descricao)}</td><td>${fmt.esc(i.lote)}</td><td>${i.quantidade}</td>
				<td>${fmt.dinheiro(i.precoFinal)}</td><td>${fmt.dinheiro(i.subtotal)}</td>
				<td><button class="btn" data-cancelar="${indice}">Cancelar item</button></td></tr>`),
			'Leia o código de barras do primeiro item.');
		document.querySelectorAll('#formas .btn').forEach(b => b.classList.toggle('p', b.dataset.forma === forma));
	}

	function mostrarCupom(v) {
		$('#cupom').hidden = false;
		$('#cupom').innerHTML = `<h3>🧾 Cupom da venda ${fmt.esc(v.id)}</h3>
			<p class="mu">Emitido em ${fmt.dataHora(v.cupomEmitidoEm)} · ${fmt.nome(v.formaPagamento)}</p>
			${fmt.tabela(['Produto', 'Lote', 'Qtd', 'Preço final', 'Subtotal'], v.itens.map(i => `<tr><td>${fmt.esc(i.descricao)}</td>
				<td>${fmt.esc(i.lote)}</td><td>${i.quantidade}</td><td>${fmt.dinheiro(i.precoFinal)}</td><td>${fmt.dinheiro(i.subtotal)}</td></tr>`), '')}
			<b class="total">${fmt.dinheiro(v.total)}</b>`;
	}

	async function carregar() {
		const id = sessionStorage.getItem('vendaAberta');
		if (id) {
			try { venda = await api.obter(`backend/venda/${encodeURIComponent(id)}`); }
			catch (_) { venda = null; }
			if (!venda || venda.situacao !== 'ABERTA') sessionStorage.removeItem('vendaAberta');
		}
		mostrar();
	}

	$('#abrir').addEventListener('click', async () => {
		venda = await api.executar('backend/venda/abertura', { operador: sessionStorage.getItem('usuarioId') });
		sessionStorage.setItem('vendaAberta', venda.id);
		forma = null;
		$('#cupom').hidden = true;
		mostrar();
		$('#leitura [name=gtin]').focus();
	});

	$('#leitura').addEventListener('submit', async evento => {
		evento.preventDefault();
		const campos = evento.target.elements;
		venda = await api.executar(`backend/venda/${venda.id}/item`,
			{ gtin: campos.gtin.value.trim(), quantidade: Number(campos.quantidade.value) || 1 });
		campos.gtin.value = '';
		campos.quantidade.value = 1;
		mostrar();
		campos.gtin.focus();
	});

	$('#itens').addEventListener('click', async evento => {
		const indice = evento.target.dataset.cancelar;
		if (indice === undefined) return;
		venda = await api.executar(`backend/venda/${venda.id}/item/${indice}/cancelamento`);
		api.sucesso('Item cancelado');
		mostrar();
	});

	$('#formas').addEventListener('click', evento => {
		if (!evento.target.dataset.forma) return;
		forma = evento.target.dataset.forma;
		mostrar();
	});

	$('#fechar').addEventListener('click', async () => {
		const fechada = await api.executar(`backend/venda/${venda.id}/fechamento`, { formaPagamento: forma });
		sessionStorage.removeItem('vendaAberta');
		api.sucesso(`Venda ${fechada.id} fechada (${fmt.nome(fechada.formaPagamento)})`);
		venda = null;
		forma = null;
		mostrar();
		mostrarCupom(fechada);
	});

	$('#cancelar').addEventListener('click', async () => {
		if (!confirm(`Cancelar a venda ${venda.id}?`)) return;
		await api.executar(`backend/venda/${venda.id}/cancelamento`);
		sessionStorage.removeItem('vendaAberta');
		api.sucesso(`Venda ${venda.id} cancelada`);
		venda = null;
		mostrar();
	});

	$('#consultar').addEventListener('click', async () => {
		const gtin = $('#gtin-preco').value.trim();
		const resposta = await api.obter(`backend/venda/preco?gtin=${encodeURIComponent(gtin)}`);
		api.sucesso(`Preço final de ${resposta.gtin}: ${fmt.dinheiro(resposta.preco)}`);
	});

	carregar();
})();
