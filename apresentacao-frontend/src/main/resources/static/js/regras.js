// Motor EDR / Regras (William): lista, cria, edita, ativa/desativa e testa regras; mostra os avisos ao gerente.
// Nenhuma regra de negócio aqui: qual campo vale para qual gatilho vem do backend (formulario) e é validado no domínio.
(function () {
	const $ = s => document.querySelector(s);
	const esc = fmt.esc;
	const formulario = $('#formulario');
	const teste = $('#teste');
	const TIPO = { AVISO: ['Aviso', 'in'], SUGESTAO_DE_PROMOCAO: ['Sugestão de promoção', 'wa'], SUGESTAO_DE_REPOSICAO: ['Sugestão de reposição', 're'] };
	let opcoes = null; // gatilhos, campos, operadores, consequências (do domínio)
	let aberta = null; // id da regra em edição; null = nova

	const nome = (lista, id) => (lista.find(o => o.id === id) || { nome: id }).nome;
	const textoCondicao = c => `${nome(opcoes.campos, c.campo)} ${nome(opcoes.operadores, c.operador)} ${c.valor}`;

	function preencher(select, itens, vazio) {
		select.innerHTML = (vazio ? `<option value="">${esc(vazio)}</option>` : '') +
			itens.map(i => `<option value="${esc(i.id)}">${esc(i.nome)}</option>`).join('');
	}

	async function pesquisar() {
		const regras = await api.obter(`backend/regra-edr/pesquisa?situacao=${$('#f-situacao').value}`);
		$('#regras').innerHTML = regras.length === 0
			? '<tr><td colspan="5" class="mu">Nenhuma regra cadastrada.</td></tr>'
			: regras.map(r => `<tr data-go="${esc(r.id)}"><td>${esc(r.nome)}</td><td>${esc(nome(opcoes.gatilhos, r.gatilho))}</td>
<td>${r.condicoes.length === 0 ? '<span class="mu">sempre</span>' : r.condicoes.map(c => esc(textoCondicao(c))).join(' <b>E</b> ')}</td>
<td>${esc(nome(opcoes.consequencias, r.consequencia))}</td>
<td><span class="b ${r.situacao === 'ATIVA' ? 'ok' : 'bl'}">${r.situacao === 'ATIVA' ? 'Ativa' : 'Inativa'}</span></td></tr>`).join('');
		const avisos = await api.obter('backend/regra-edr/notificacoes');
		$('#notificacoes').innerHTML = avisos.length === 0
			? '<tr><td colspan="4" class="mu">Nenhum aviso ainda. Os avisos aparecem quando uma regra dispara numa venda.</td></tr>'
			: avisos.map(n => { const [t, b] = TIPO[n.tipo] || [n.tipo, 'in'];
				const acao = n.tipo === 'SUGESTAO_DE_PROMOCAO' ? '<a class="btn" href="promocoes.html">Criar promoção</a>' : '';
				return `<tr><td>${esc(fmt.dataHora(n.criadaEm))}</td><td><span class="b ${b}">${esc(t)}</span></td><td>${esc(n.texto)}</td><td>${acao}</td></tr>`; }).join('');
	}

	// Uma linha de condição: os campos dependem do gatilho e os operadores dependem do campo (listas do domínio)
	function linhaCondicao(condicao) {
		const linha = document.createElement('div');
		linha.className = 'bar';
		linha.innerHTML = `<select name="campo"></select><select name="operador"></select>
<input name="valor" placeholder="Valor" required><button type="button" class="btn" title="Remover">✕</button>`;
		const [campo, operador, valor] = linha.querySelectorAll('select, input');
		const atualizarCampos = () => {
			const atual = campo.value;
			preencher(campo, opcoes.campos.filter(c => c.gatilhos.includes(formulario.gatilho.value)));
			if ([...campo.options].some(o => o.value === atual)) campo.value = atual;
			atualizarOperadores();
		};
		const atualizarOperadores = () => {
			const atual = operador.value;
			const permitidos = (opcoes.campos.find(c => c.id === campo.value) || { operadores: [] }).operadores;
			preencher(operador, opcoes.operadores.filter(o => permitidos.includes(o.id)));
			if ([...operador.options].some(o => o.value === atual)) operador.value = atual;
			valor.placeholder = campo.value === 'TAG' ? 'Ex.: PERECIVEL' : 'Número';
		};
		linha.atualizar = atualizarCampos;
		campo.addEventListener('change', atualizarOperadores);
		linha.querySelector('button').addEventListener('click', () => linha.remove());
		atualizarCampos();
		if (condicao) { campo.value = condicao.campo; atualizarOperadores(); operador.value = condicao.operador; valor.value = condicao.valor; }
		$('#condicoes').appendChild(linha);
	}

	function mostrar(regra) {
		aberta = regra ? regra.id : null;
		formulario.reset();
		$('#condicoes').innerHTML = '';
		formulario.nome.value = regra ? regra.nome : '';
		formulario.gatilho.value = regra ? regra.gatilho : opcoes.gatilhos[0].id;
		formulario.consequencia.value = regra ? regra.consequencia : opcoes.consequencias[0].id;
		(regra ? regra.condicoes : [null]).forEach(linhaCondicao);
		$('#desativar').hidden = !regra || regra.situacao !== 'ATIVA';
		$('#ativar').hidden = !regra || regra.situacao !== 'INATIVA';
		$('#f-titulo').textContent = regra ? `Regra ${regra.nome}` : 'Nova regra';
		teste.hidden = !regra;
		$('#resultado').textContent = '';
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

	$('#filtro').addEventListener('submit', e => { e.preventDefault(); pesquisar().catch(() => {}); });
	$('#nova').addEventListener('click', () => mostrar(null));
	$('#regras').addEventListener('click', async e => {
		const linha = e.target.closest('tr[data-go]');
		if (!linha) return;
		mostrar(await api.obter(`backend/regra-edr/${encodeURIComponent(linha.dataset.go)}/edicao`));
	});
	formulario.gatilho.addEventListener('change', () => $('#condicoes').querySelectorAll('.bar').forEach(l => l.atualizar()));
	$('#mais-condicao').addEventListener('click', () => linhaCondicao(null));
	$('#cancelar').addEventListener('click', voltar);
	formulario.addEventListener('submit', e => {
		e.preventDefault();
		const regra = {
			nome: formulario.nome.value.trim(),
			gatilho: formulario.gatilho.value,
			consequencia: formulario.consequencia.value,
			condicoes: [...$('#condicoes').querySelectorAll('.bar')].map(l => ({
				campo: l.querySelector('[name=campo]').value || null,
				operador: l.querySelector('[name=operador]').value || null,
				valor: l.querySelector('[name=valor]').value.trim()
			}))
		};
		if (aberta === null) {
			executar('backend/regra-edr/criacao', regra, `Regra ${regra.nome} criada`);
		} else {
			executar(`backend/regra-edr/${encodeURIComponent(aberta)}/salvar`, regra, `Regra ${regra.nome} salva`);
		}
	});
	$('#desativar').addEventListener('click', () =>
		executar(`backend/regra-edr/${encodeURIComponent(aberta)}/desativar`, undefined, 'Regra desativada'));
	$('#ativar').addEventListener('click', () =>
		executar(`backend/regra-edr/${encodeURIComponent(aberta)}/ativar`, undefined, 'Regra ativada'));

	teste.sku.addEventListener('change', async () => {
		teste.lote.querySelectorAll('option:not([value=""])').forEach(o => o.remove());
		if (!teste.sku.value) return;
		const lotes = await api.obter(`backend/lote/pesquisa?sku=${encodeURIComponent(teste.sku.value)}`);
		teste.lote.insertAdjacentHTML('beforeend', lotes.map(l => `<option value="${esc(l.id)}">${esc(l.numero)} · ${l.quantidade} un</option>`).join(''));
	});
	teste.addEventListener('submit', async e => {
		e.preventDefault();
		const numero = c => c.value === '' ? null : Number(c.value);
		const corpo = {
			sku: teste.sku.value, lote: teste.lote.value || null,
			tags: teste.tags.value.split(',').map(t => t.trim()).filter(t => t),
			estoque: numero(teste.estoque), diasParaVencer: numero(teste.diasParaVencer)
		};
		try {
			const r = await api.executar(`backend/regra-edr/${encodeURIComponent(aberta)}/testar`, corpo);
			$('#resultado').innerHTML = r.dispararia
				? `<span class="b ok">Dispararia</span> ${esc(r.consequencia)}<br><span class="mu">Evento: ${esc(r.evento)}</span>`
				: `<span class="b bl">Não dispararia</span> <span class="mu">Evento: ${esc(r.evento)}</span>`;
		} catch (_) { /* api.js já mostrou a mensagem */ }
	});

	Promise.all([api.obter('backend/regra-edr/formulario'), api.obter('backend/sku/pesquisa?situacao=ATIVO')])
		.then(([dados, skus]) => {
			opcoes = dados;
			preencher(formulario.gatilho, opcoes.gatilhos);
			preencher(formulario.consequencia, opcoes.consequencias);
			preencher(teste.sku, skus.map(s => ({ id: s.id, nome: s.descricao })), 'Produto');
		})
		.then(pesquisar)
		.catch(() => {});
})();
