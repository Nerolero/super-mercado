// Gerenciar Recall (Tomás). Usa backend/recall/*.
(function () {
	const $ = s => document.querySelector(s);
	let recalls = [];
	let aba = 'abertos';
	let aberto = null;

	async function carregar() {
		recalls = await api.obter('backend/recall/pesquisa');
		listar();
		if (aberto) detalhar(aberto);
	}

	function listar() {
		const daAba = recalls.filter(r => (r.etapa === 'ENCERRADO') === (aba === 'encerrados'));
		$('#lista').innerHTML = fmt.tabela(['Comunicado', 'Origem', 'SKU', 'Lotes', 'Recolhidas', 'Etapa', 'Abertura'],
			daAba.map(r => {
				const aRecolher = r.tarefas.reduce((s, t) => s + t.quantidadeARecolher, 0);
				const recolhida = r.tarefas.reduce((s, t) => s + t.quantidadeRecolhida, 0);
				return `<tr data-go="${fmt.esc(r.id)}"><td><b>${fmt.esc(r.id)}</b></td><td>${fmt.nome(r.origem)}</td><td>${fmt.esc(r.sku)}</td>
					<td>${r.tarefas.length}</td><td>${recolhida} de ${aRecolher}</td><td>${fmt.badge(r.etapa)}</td><td>${fmt.dataHora(r.abertura)}</td></tr>`;
			}), aba === 'abertos' ? 'Nenhum recall aberto' : 'Nenhum recall encerrado');
	}

	function detalhar(id) {
		aberto = id;
		const r = recalls.find(x => x.id === id);
		if (!r) { $('#detalhe').innerHTML = ''; return; }
		const aRecolher = r.tarefas.reduce((s, t) => s + t.quantidadeARecolher, 0);
		const recolhida = r.tarefas.reduce((s, t) => s + t.quantidadeRecolhida, 0);
		const encerrado = r.etapa === 'ENCERRADO';
		const etapas = ['EM_QUARENTENA', 'RECOLHENDO', 'ENCERRADO'];
		const atual = etapas.indexOf(r.etapa);
		$('#detalhe').innerHTML = `<div class="alert ba"><b>${fmt.esc(r.id)}</b> · ${fmt.nome(r.origem)} · ${fmt.esc(r.sku)} · ${fmt.esc(r.motivo)}</div>
			<div class="card"><div class="tl">${etapas.map((e, i) => `<span class="${i <= atual ? 'on' : ''}">${fmt.nome(e)}</span>`).join('')}</div></div>
			<h3>Tarefas de recolhimento</h3>
			${fmt.tabela(['Lote', 'A recolher', 'Recolhida', 'Falta', 'Concluída', encerrado ? '' : 'Recolher agora'], r.tarefas.map(t => `<tr>
				<td>${fmt.esc(t.lote)}</td><td>${t.quantidadeARecolher}</td><td>${t.quantidadeRecolhida}</td>
				<td>${t.quantidadeARecolher - t.quantidadeRecolhida}</td><td>${t.concluida ? '☑' : '☐'}</td>
				<td>${encerrado || t.concluida ? '' : `<input type="number" min="1" max="${t.quantidadeARecolher - t.quantidadeRecolhida}"
					value="${t.quantidadeARecolher - t.quantidadeRecolhida}" style="width:90px" data-qtd="${fmt.esc(t.lote)}">
					<button class="btn" data-recolher="${fmt.esc(t.lote)}">Registrar</button>`}</td></tr>`), '')}
			<div class="card">${recolhida} de ${aRecolher} unidades recolhidas
				<div class="bar2"><i style="width:${aRecolher ? Math.round(100 * recolhida / aRecolher) : 0}%"></i></div><br>
				${encerrado ? `Destino final: <b>${fmt.nome(r.destinoFinal)}</b> · encerrado em ${fmt.dataHora(r.encerramento)}` : `
				<div class="bar"><label class="f" style="margin:0"><span>Destino final</span><select id="destino">
					<option value="">— escolher —</option>
					<option value="DEVOLUCAO_AO_CD"${r.destinoFinal === 'DEVOLUCAO_AO_CD' ? ' selected' : ''}>Devolução ao CD</option>
					<option value="DESTRUICAO"${r.destinoFinal === 'DESTRUICAO' ? ' selected' : ''}>Destruição</option></select></label>
					<button class="btn" id="definir-destino" style="align-self:flex-end">Definir destino</button>
					<button class="btn d" id="encerrar" style="align-self:flex-end">Encerrar recall</button></div>
				<p class="mu">Com “Devolução ao CD”, os lotes continuam em quarentena até a devolução ao CD ser enviada. Com “Destruição”, os lotes são descartados.</p>`}
			</div>`;
	}

	$('#abas').addEventListener('click', e => {
		if (!e.target.dataset.aba) return;
		aba = e.target.dataset.aba;
		document.querySelectorAll('#abas button').forEach(b => b.classList.toggle('on', b === e.target));
		aberto = null;
		$('#detalhe').innerHTML = '';
		listar();
	});

	$('#lista').addEventListener('click', e => {
		const linha = e.target.closest('tr[data-go]');
		if (linha) detalhar(linha.dataset.go);
	});

	$('#detalhe').addEventListener('click', async e => {
		if (e.target.dataset.recolher) {
			const lote = e.target.dataset.recolher;
			const quantidade = Number(document.querySelector(`[data-qtd="${CSS.escape(lote)}"]`).value);
			await api.executar(`backend/recall/${encodeURIComponent(aberto)}/recolhimento`, { lote, quantidade });
			api.sucesso('Recolhimento registrado');
		} else if (e.target.id === 'definir-destino') {
			await api.executar(`backend/recall/${encodeURIComponent(aberto)}/destino`, { destino: $('#destino').value || null });
			api.sucesso('Destino final definido');
		} else if (e.target.id === 'encerrar') {
			await api.executar(`backend/recall/${encodeURIComponent(aberto)}/encerramento`);
			api.sucesso(`Recall ${aberto} encerrado`);
		} else return;
		await carregar();
	});

	$('#novo').addEventListener('click', () => { $('#registro').hidden = false; $('#lotes').innerHTML = ''; });
	$('#fechar-registro').addEventListener('click', () => { $('#registro').hidden = true; });

	$('#buscar-lotes').addEventListener('click', async () => {
		const sku = $('#registro [name=sku]').value.trim();
		const lotes = await api.obter(`backend/recall/lotes-do-sku?sku=${encodeURIComponent(sku)}`);
		$('#lotes').innerHTML = `<p class="mu">Lotes do SKU recebidos do CD. Escolha os afetados.</p>` + fmt.tabela(['', 'Lote', 'Número', 'Validade', 'Qtd em estoque'],
			lotes.map(l => `<tr><td><input type="checkbox" name="lote" value="${fmt.esc(l.lote)}" checked></td><td>${fmt.esc(l.lote)}</td>
				<td>${fmt.esc(l.numero)}</td><td>${fmt.data(l.validade)}</td><td>${l.quantidade}</td></tr>`),
			'Nenhum lote deste SKU na loja');
	});

	$('#registro').addEventListener('submit', async e => {
		e.preventDefault();
		const f = e.target.elements;
		const lotes = [...document.querySelectorAll('#lotes [name=lote]:checked')].map(c => c.value);
		const numero = f.numero.value.trim();
		await api.executar('backend/recall/criacao', { numero, origem: f.origem.value, sku: f.sku.value.trim(), motivo: f.motivo.value, lotes });
		api.sucesso(`Recall ${numero} registrado · ${lotes.length} lote(s) em quarentena`);
		e.target.reset();
		e.target.hidden = true;
		aberto = numero;
		await carregar();
	});

	carregar();
})();
