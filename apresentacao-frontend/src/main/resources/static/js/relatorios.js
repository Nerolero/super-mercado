// Consultar Relatórios (Tomás, só leitura). Usa backend/relatorio/vendas e backend/relatorio/devolucoes.
(function () {
	const $ = s => document.querySelector(s);
	const periodo = $('#periodo');
	periodo.elements.inicio.value = fmt.iso(fmt.diasAtras(30));
	periodo.elements.fim.value = fmt.iso(fmt.hoje());

	const cartao = (titulo, valor, detalhe) => `<div class="card"><small>${fmt.esc(titulo)}</small><b class="n">${valor}</b>${detalhe ? `<small>${fmt.esc(detalhe)}</small>` : ''}</div>`;
	const barra = (rotulo, valor, maximo) => `<div style="margin-bottom:8px"><small>${rotulo}</small>
		<div class="bar2"><i style="width:${maximo ? Math.round(100 * valor / maximo) : 0}%"></i></div></div>`;

	function vendas(r) {
		const maior = Math.max(0, ...r.porDia.map(d => Number(d.total)));
		$('#vendas').innerHTML = `<div class="grid">${cartao('Vendas concluídas', r.vendasConcluidas)}${cartao('Faturamento', fmt.dinheiro(r.total))}
			${cartao('Ticket médio', fmt.dinheiro(r.ticketMedio))}${cartao('Vendas canceladas', r.vendasCanceladas)}</div>
			<div class="grid"><div class="card"><h4>Por forma de pagamento</h4>${fmt.tabela(['Forma', 'Vendas', 'Total'],
				r.porFormaDePagamento.map(f => `<tr><td>${fmt.nome(f.formaPagamento)}</td><td>${f.vendas}</td><td>${fmt.dinheiro(f.total)}</td></tr>`), 'Nenhuma venda concluída')}</div>
			<div class="card"><h4>Faturamento por dia</h4>${r.porDia.length ? r.porDia.map(d => barra(`${fmt.data(d.dia)} · ${d.vendas} venda(s) · ${fmt.dinheiro(d.total)}`, Number(d.total), maior)).join('') : '<p class="mu">Sem vendas no período</p>'}</div></div>
			<h3>SKUs mais vendidos</h3>${fmt.tabela(['SKU', 'Produto', 'Unidades', 'Total'],
				r.skusMaisVendidos.map(s => `<tr><td>${fmt.esc(s.sku)}</td><td>${fmt.esc(s.descricao)}</td><td>${s.quantidade}</td><td>${fmt.dinheiro(s.total)}</td></tr>`), 'Nenhum item vendido')}`;
	}

	function devolucoes(r) {
		const contagens = lista => fmt.tabela(['', 'Devoluções', 'Unidades'], lista.map(c => `<tr><td>${fmt.nome(c.chave)}</td><td>${c.devolucoes}</td><td>${c.unidades}</td></tr>`), 'Nenhuma devolução');
		$('#devolucoes').innerHTML = `<div class="grid">${cartao('Devoluções de cliente', r.devolucoes)}${cartao('Unidades devolvidas', r.unidades)}
			${cartao('Devoluções ao CD abertas', r.devolucoesAoCdAbertas)}${cartao('Enviadas ao CD', r.devolucoesAoCdEnviadas)}${cartao('Concluídas', r.devolucoesAoCdConcluidas)}</div>
			<div class="grid"><div class="card"><h4>Por motivo</h4>${contagens(r.porMotivo)}</div><div class="card"><h4>Por destinação</h4>${contagens(r.porDestinacao)}</div></div>
			<h3>Recalls abertos</h3>${fmt.tabela(['Recall', 'SKU', 'Etapa', 'Recolhidas'], r.recallsAbertos.map(x => `<tr><td>${fmt.esc(x.recall)}</td>
				<td>${fmt.esc(x.sku)}</td><td>${fmt.badge(x.etapa)}</td><td>${x.recolhida} de ${x.aRecolher}</td></tr>`), 'Nenhum recall aberto')}`;
	}

	async function atualizar() {
		const f = periodo.elements;
		const parametros = `inicio=${f.inicio.value}&fim=${f.fim.value}`;
		const [rv, rd] = await Promise.all([api.obter(`backend/relatorio/vendas?${parametros}`), api.obter(`backend/relatorio/devolucoes?${parametros}`)]);
		vendas(rv);
		devolucoes(rd);
	}

	$('#abas').addEventListener('click', e => {
		const aba = e.target.dataset.aba;
		if (!aba) return;
		document.querySelectorAll('#abas button').forEach(b => b.classList.toggle('on', b === e.target));
		$('#vendas').hidden = aba !== 'vendas';
		$('#devolucoes').hidden = aba !== 'devolucoes';
	});
	periodo.addEventListener('submit', e => { e.preventDefault(); atualizar(); });
	atualizar();
})();
