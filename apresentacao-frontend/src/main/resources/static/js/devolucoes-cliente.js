// Gerenciar Devoluções de Cliente (B2C) (Tomás). Usa backend/devolucao-de-cliente/* e backend/venda/{id}.
(function () {
	const $ = s => document.querySelector(s);
	let devolucoes = [];
	let aba = 'aguardando';

	async function carregar() {
		devolucoes = await api.obter('backend/devolucao-de-cliente/pesquisa');
		listar();
	}

	function listar() {
		const aguardando = aba === 'aguardando';
		const daAba = devolucoes.filter(d => (d.destinacao == null) === aguardando);
		$('#lista').innerHTML = fmt.tabela(['Devolução', 'Venda', 'SKU', 'Lote', 'Qtd', 'Motivo', 'Registrada em', aguardando ? 'Destinação' : 'Destinação'],
			daAba.map(d => `<tr><td><b>${fmt.esc(d.id)}</b></td><td>${fmt.esc(d.venda)}</td><td>${fmt.esc(d.sku)}</td><td>${fmt.esc(d.lote)}</td>
				<td>${d.quantidade}</td><td>${fmt.nome(d.motivo)}</td><td>${fmt.dataHora(d.registradaEm)}</td>
				<td>${aguardando
					? `<button class="btn" data-id="${fmt.esc(d.id)}" data-destinacao="RETORNAR_AO_ESTOQUE">Retornar ao estoque</button>
					   <button class="btn" data-id="${fmt.esc(d.id)}" data-destinacao="AVARIA">Avaria</button>`
					: `${fmt.nome(d.destinacao)} · ${fmt.dataHora(d.destinadaEm)}`}</td></tr>`),
			aguardando ? 'Nenhuma devolução aguardando destinação' : 'Nenhuma devolução destinada');
	}

	$('#abas').addEventListener('click', e => {
		if (!e.target.dataset.aba) return;
		aba = e.target.dataset.aba;
		document.querySelectorAll('#abas button').forEach(b => b.classList.toggle('on', b === e.target));
		listar();
	});

	$('#lista').addEventListener('click', async e => {
		const { id, destinacao } = e.target.dataset;
		if (!destinacao) return;
		await api.executar(`backend/devolucao-de-cliente/${encodeURIComponent(id)}/destinacao`, { destinacao });
		api.sucesso(`Devolução ${id}: ${fmt.nome(destinacao)}`);
		await carregar();
	});

	$('#nova').addEventListener('click', () => { $('#registro').hidden = false; });
	$('#fechar-registro').addEventListener('click', () => { $('#registro').hidden = true; });

	$('#buscar-venda').addEventListener('click', async () => {
		const id = $('#registro [name=venda]').value.trim();
		const venda = await api.obter(`backend/venda/${encodeURIComponent(id)}`);
		$('#venda').innerHTML = `<p class="mu">Venda ${fmt.esc(venda.id)} · ${fmt.nome(venda.situacao)} · cupom de ${fmt.dataHora(venda.cupomEmitidoEm)}. Escolha o item devolvido.</p>`
			+ fmt.tabela(['', 'Produto', 'SKU', 'Lote', 'Qtd vendida', 'Preço final'], venda.itens.map((i, n) => `<tr>
				<td><input type="radio" name="lote" value="${fmt.esc(i.lote)}"${n === 0 ? ' checked' : ''}></td><td>${fmt.esc(i.descricao)}</td>
				<td>${fmt.esc(i.sku)}</td><td>${fmt.esc(i.lote)}</td><td>${i.quantidade}</td><td>${fmt.dinheiro(i.precoFinal)}</td></tr>`), 'A venda não tem itens');
	});

	$('#registro').addEventListener('submit', async e => {
		e.preventDefault();
		const f = e.target.elements;
		const lote = document.querySelector('#venda [name=lote]:checked');
		const resposta = await api.executar('backend/devolucao-de-cliente/criacao', {
			venda: f.venda.value.trim(), lote: lote ? lote.value : null,
			quantidade: Number(f.quantidade.value), motivo: f.motivo.value || null
		});
		api.sucesso(`Devolução ${resposta.id} registrada`);
		e.target.reset();
		$('#venda').innerHTML = '';
		e.target.hidden = true;
		await carregar();
	});

	carregar();
})();
