// Auditoria do EDR (Tomás, só leitura). Usa backend/auditoria/pesquisa.
(function () {
	const periodo = document.getElementById('periodo');
	periodo.elements.inicio.value = fmt.iso(fmt.diasAtras(7));
	periodo.elements.fim.value = fmt.iso(fmt.hoje());

	async function pesquisar() {
		const f = periodo.elements;
		const execucoes = await api.obter(`backend/auditoria/pesquisa?inicio=${f.inicio.value}&fim=${f.fim.value}`);
		document.getElementById('lista').innerHTML = fmt.tabela(['Data e hora', 'Regra', 'Gatilho', 'Evento', 'Consequência'],
			execucoes.map(x => `<tr><td>${fmt.dataHora(x.dataHora)}</td><td>${fmt.esc(x.regra)}</td><td>${fmt.esc(x.gatilho)}</td>
				<td>${fmt.esc(x.evento)}</td><td>${fmt.esc(x.consequencia)}</td></tr>`),
			'Nenhuma execução de regra no período');
	}

	periodo.addEventListener('submit', e => { e.preventDefault(); pesquisar(); });
	pesquisar();
})();
