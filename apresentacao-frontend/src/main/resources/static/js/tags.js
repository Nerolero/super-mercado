// Gerenciar Tags (William): lista, cria, edita a descrição e apaga tags customizadas.
// Nenhuma regra de negócio aqui: formato do nome, tag base e tag em uso são validados no domínio.
(function () {
	const $ = s => document.querySelector(s);
	const esc = s => String(s).replace(/[&<>"]/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]));
	const formulario = $('#formulario');
	let aberta = null; // id (nome) da tag em edição; null = nova

	async function pesquisar() {
		const tags = await api.obter('backend/tag/pesquisa');
		$('#tags').innerHTML = tags.length === 0
			? '<tr><td colspan="4" class="mu">Nenhuma tag cadastrada.</td></tr>'
			: tags.map(t => `<tr data-go="${esc(t.id)}"><td><span class="tag">${esc(t.id)}</span></td>
<td>${esc(t.descricao)}</td><td><span class="b ${t.base ? 'in' : 'ok'}">${t.base ? 'Base' : 'Customizada'}</span></td>
<td>${t.produtos}</td></tr>`).join('');
	}

	function mostrar(tag) {
		aberta = tag ? tag.id : null;
		formulario.reset();
		formulario.nome.value = tag ? tag.id : '';
		formulario.nome.readOnly = tag !== null;
		formulario.descricao.value = tag ? tag.descricao : '';
		const base = tag !== null && tag.base;
		formulario.descricao.readOnly = base;
		$('#aviso-base').hidden = !base;
		$('#salvar').hidden = base;
		$('#apagar').hidden = tag === null || base;
		$('#f-titulo').textContent = tag === null ? 'Nova tag' : `Tag ${tag.id}`;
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

	$('#nova').addEventListener('click', () => mostrar(null));
	$('#tags').addEventListener('click', async e => {
		const linha = e.target.closest('tr[data-go]');
		if (!linha) return;
		mostrar(await api.obter(`backend/tag/${encodeURIComponent(linha.dataset.go)}/edicao`));
	});
	$('#cancelar').addEventListener('click', voltar);
	formulario.addEventListener('submit', e => {
		e.preventDefault();
		const dados = { nome: formulario.nome.value.trim(), descricao: formulario.descricao.value.trim() };
		if (aberta === null) {
			executar('backend/tag/criacao', dados, `Tag ${dados.nome} criada`);
		} else {
			executar(`backend/tag/${encodeURIComponent(aberta)}/salvar`, dados, `Tag ${aberta} salva`);
		}
	});
	$('#apagar').addEventListener('click', () => {
		if (!confirmarApagar()) return;
		executar(`backend/tag/${encodeURIComponent(aberta)}/apagar`, undefined, `Tag ${aberta} apagada`);
	});

	// Sem window.confirm (bloqueia a página): o botão pede um segundo clique
	let confirmando = false;
	function confirmarApagar() {
		if (confirmando) { confirmando = false; return true; }
		confirmando = true;
		$('#apagar').textContent = 'Clique de novo para apagar';
		setTimeout(() => { confirmando = false; $('#apagar').textContent = 'Apagar'; }, 3000);
		return false;
	}

	pesquisar().catch(() => {});
})();
