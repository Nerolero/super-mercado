// Acesso à API REST do backend. Em caso de erro mostra a mensagem devolvida pelo domínio
// (HTTP 400 + { "mensagem": "..." }), que é o mesmo texto dos cenários .feature.
const api = (function () {
	function aviso(texto, erro) {
		document.querySelectorAll('#toast').forEach(e => e.remove());
		const e = document.createElement('div');
		e.id = 'toast';
		e.textContent = (erro ? '✖ ' : '✔ ') + texto;
		if (erro) e.style.background = 'var(--ba)';
		document.body.appendChild(e);
		setTimeout(() => e.remove(), erro ? 5000 : 2200);
	}

	async function requisitar(metodo, url, corpo) {
		const opcoes = { method: metodo, headers: { 'Accept': 'application/json' } };
		if (corpo !== undefined) {
			opcoes.headers['Content-Type'] = 'application/json';
			opcoes.body = JSON.stringify(corpo);
		}
		let resposta;
		try {
			resposta = await fetch(url, opcoes);
		} catch (falha) {
			aviso('Não foi possível falar com o servidor', true);
			throw falha;
		}
		const texto = await resposta.text();
		let dados = null;
		try { dados = texto ? JSON.parse(texto) : null; } catch (_) { dados = texto; }
		if (!resposta.ok) {
			const mensagem = (dados && dados.mensagem) || `Erro ${resposta.status}`;
			aviso(mensagem, true);
			throw new Error(mensagem);
		}
		return dados;
	}

	// Aula 12: leituras são GET; toda escrita é POST com caminho de verbo
	// (criacao, {id}/salvar, {id}/<acao>). Não há PUT nem DELETE.
	return {
		obter: caminho => requisitar('GET', caminho),
		executar: (caminho, corpo) => requisitar('POST', caminho, corpo),
		sucesso: texto => aviso(texto, false),
		erro: texto => aviso(texto, true)
	};
})();
