// Gerenciar Produtos: lista os SKUs (p03), cadastra (p04n), edita, inativa e reativa (p04).
// Nenhuma regra de negócio aqui: GTIN, NCM, CEST, preço e situação são validados no domínio.
(function () {
	const $ = s => document.querySelector(s);
	const esc = s => String(s).replace(/[&<>"]/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]));
	const real = v => Number(v).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
	const SELO = { ATIVO: 'ok', INATIVO: 'bl' };
	const formulario = $('#formulario');
	let aberto = null; // id (GTIN) do SKU em edição; null = novo

	function opcoes(select, itens, valor, texto) {
		select.querySelectorAll('option:not([value=""])').forEach(o => o.remove());
		select.insertAdjacentHTML('beforeend', itens.map(i => `<option value="${esc(valor(i))}">${esc(texto(i))}</option>`).join(''));
	}

	async function pesquisar() {
		const parametros = new URLSearchParams({
			texto: $('#texto').value.trim(), categoria: $('#f-categoria').value, situacao: $('#f-situacao').value
		});
		const skus = await api.obter(`backend/sku/pesquisa?${parametros}`);
		$('#skus').innerHTML = skus.length === 0
			? '<tr><td colspan="6" class="mu">Nenhum produto encontrado.</td></tr>'
			: skus.map(s => `<tr data-go="${esc(s.id)}"><td>${esc(s.descricao)}</td><td>${esc(s.id)}</td>
<td>${esc(s.categoriaNome)}</td><td>${esc(s.unidadeDeMedida)}</td><td>${real(s.precoDeVenda)}</td>
<td><span class="b ${SELO[s.situacao] || 'in'}">${esc(s.situacao)}</span></td></tr>`).join('');
	}

	function mostrar(dados, id) {
		aberto = id;
		const sku = dados.sku;
		opcoes(formulario.categoria, dados.categorias, c => c.id, c => c.nome);
		formulario.unidadeDeMedida.innerHTML = dados.unidades.map(u => `<option>${esc(u)}</option>`).join('');
		formulario.reset();
		formulario.gtin.value = sku.gtin || '';
		formulario.gtin.readOnly = id !== null; // o GTIN é o id e não muda depois do cadastro (D75)
		formulario.descricao.value = sku.descricao || '';
		formulario.ncm.value = sku.ncm || '';
		formulario.cest.value = sku.cest || '';
		if (sku.unidadeDeMedida) formulario.unidadeDeMedida.value = sku.unidadeDeMedida;
		formulario.categoria.value = sku.categoria || '';
		formulario.tags.value = (sku.tags || []).join(', ');
		formulario.precoDeVenda.value = sku.precoDeVenda ?? '';
		$('#f-titulo').innerHTML = id === null ? 'Novo produto'
			: `${esc(sku.descricao)} <span class="b ${SELO[sku.situacao] || 'in'}">${esc(sku.situacao)}</span>`;
		$('#inativar').hidden = id === null || sku.situacao !== 'ATIVO';
		$('#reativar').hidden = id === null || sku.situacao !== 'INATIVO';
		$('#lista').hidden = true;
		$('#edicao').hidden = false;
	}

	function voltar() {
		$('#edicao').hidden = true;
		$('#lista').hidden = false;
		pesquisar().catch(() => {});
	}

	function dadosDoFormulario() {
		return {
			gtin: formulario.gtin.value.trim(),
			descricao: formulario.descricao.value.trim(),
			ncm: formulario.ncm.value.trim(),
			cest: formulario.cest.value.trim(),
			unidadeDeMedida: formulario.unidadeDeMedida.value,
			categoria: formulario.categoria.value,
			tags: formulario.tags.value.split(',').map(t => t.trim()).filter(t => t),
			precoDeVenda: formulario.precoDeVenda.value === '' ? null : Number(formulario.precoDeVenda.value)
		};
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

	$('#filtro').addEventListener('submit', e => {
		e.preventDefault();
		pesquisar().catch(() => {});
	});
	$('#novo').addEventListener('click', async () => mostrar(await api.obter('backend/sku/criacao'), null));
	$('#skus').addEventListener('click', async e => {
		const linha = e.target.closest('tr[data-go]');
		if (!linha) return;
		const id = linha.dataset.go;
		mostrar(await api.obter(`backend/sku/${encodeURIComponent(id)}/edicao`), id);
	});
	$('#cancelar').addEventListener('click', voltar);
	formulario.addEventListener('submit', e => {
		e.preventDefault();
		const sku = dadosDoFormulario();
		if (aberto === null) {
			executar('backend/sku/cadastrar', sku, `Produto ${sku.descricao} cadastrado`);
		} else {
			executar(`backend/sku/${encodeURIComponent(aberto)}/salvar`, sku, `Produto ${sku.descricao} salvo`);
		}
	});
	$('#inativar').addEventListener('click', () =>
		executar(`backend/sku/${encodeURIComponent(aberto)}/inativar`, undefined, 'Produto inativado'));
	$('#reativar').addEventListener('click', () =>
		executar(`backend/sku/${encodeURIComponent(aberto)}/reativar`, undefined, 'Produto reativado'));

	// Filtro de categorias: a mesma lista fixa do formulário
	api.obter('backend/sku/criacao')
		.then(dados => opcoes($('#f-categoria'), dados.categorias, c => c.id, c => c.nome))
		.then(pesquisar)
		.catch(() => {});
})();
