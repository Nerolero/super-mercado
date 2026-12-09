// Gerenciar Devoluções ao CD (B2B) (Tomás). Usa backend/devolucao-ao-cd/*.
(function () {
	const $ = s => document.querySelector(s);
	let devolucoes = [];
	let aba = 'ABERTA';

	async function carregar() {
		devolucoes = await api.obter('backend/devolucao-ao-cd/pesquisa');
		listar();
	}

	function listar() {
		const daAba = devolucoes.filter(d => d.situacao === aba);
		$('#lista').innerHTML = fmt.tabela(['Devolução', 'Motivo', 'Lotes', 'Unidades', 'Abertura', 'Guia', 'Situação', ''],
			daAba.map(d => `<tr><td><b>${fmt.esc(d.id)}</b></td><td>${fmt.esc(d.motivo)}</td>
				<td>${d.itens.map(i => `${fmt.esc(i.lote)} (${i.quantidade})`).join(', ')}</td><td>${d.quantidadeTotal}</td>
				<td>${fmt.dataHora(d.abertura)}</td><td>${d.guia ? `${fmt.esc(d.guia)} · ${fmt.data(d.dataDaGuia)}` : '—'}</td>
				<td>${fmt.badge(d.situacao)}</td>
				<td>${d.situacao === 'ABERTA' ? `<button class="btn" data-enviar="${fmt.esc(d.id)}">Enviar ao CD</button>`
					: d.situacao === 'ENVIADA_AO_CD' ? `<button class="btn" data-concluir="${fmt.esc(d.id)}">Concluir</button>`
					: fmt.dataHora(d.conclusao)}</td></tr>`),
			'Nenhuma devolução ao CD nesta situação');
	}

	$('#abas').addEventListener('click', e => {
		if (!e.target.dataset.aba) return;
		aba = e.target.dataset.aba;
		document.querySelectorAll('#abas button').forEach(b => b.classList.toggle('on', b === e.target));
		listar();
	});

	$('#lista').addEventListener('click', async e => {
		const { enviar, concluir } = e.target.dataset;
		if (enviar) {
			await api.executar(`backend/devolucao-ao-cd/${encodeURIComponent(enviar)}/envio`);
			api.sucesso(`Devolução ${enviar} enviada ao CD · guia GD-${enviar}`);
		} else if (concluir) {
			await api.executar(`backend/devolucao-ao-cd/${encodeURIComponent(concluir)}/conclusao`);
			api.sucesso(`Devolução ${concluir} concluída`);
		} else return;
		await carregar();
	});

	$('#nova').addEventListener('click', async () => {
		const lotes = await api.obter('backend/devolucao-ao-cd/lotes-em-quarentena');
		$('#lotes').innerHTML = fmt.tabela(['', 'Lote', 'Número', 'SKU', 'Em quarentena', 'Devolver'],
			lotes.map(l => `<tr><td><input type="checkbox" data-lote="${fmt.esc(l.lote)}" checked></td><td>${fmt.esc(l.lote)}</td>
				<td>${fmt.esc(l.numero)}</td><td>${fmt.esc(l.sku)}</td><td>${l.quantidade}</td>
				<td><input type="number" min="1" max="${l.quantidade}" value="${l.quantidade}" style="width:90px" data-qtd="${fmt.esc(l.lote)}"></td></tr>`),
			'Nenhum lote em quarentena');
		$('#registro').hidden = false;
	});
	$('#fechar-registro').addEventListener('click', () => { $('#registro').hidden = true; });

	$('#registro').addEventListener('submit', async e => {
		e.preventDefault();
		const itens = [...document.querySelectorAll('#lotes [data-lote]:checked')].map(c => ({
			lote: c.dataset.lote,
			quantidade: Number(document.querySelector(`[data-qtd="${CSS.escape(c.dataset.lote)}"]`).value)
		}));
		const resposta = await api.executar('backend/devolucao-ao-cd/criacao', { motivo: e.target.elements.motivo.value, itens });
		api.sucesso(`Devolução ao CD ${resposta.id} aberta`);
		e.target.reset();
		e.target.hidden = true;
		await carregar();
	});

	carregar();
})();
