// Formatação comum das páginas do Tomás (dinheiro, datas, nomes dos valores dos enums).
const fmt = (function () {
	const moeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });
	const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
	const NOMES = {
		ABERTA: 'Aberta', CONCLUIDA: 'Concluída', CANCELADA: 'Cancelada',
		DINHEIRO: 'Dinheiro', CARTAO_DE_DEBITO: 'Cartão de débito', CARTAO_DE_CREDITO: 'Cartão de crédito', PIX: 'Pix',
		DEFEITO: 'Defeito', ARREPENDIMENTO: 'Arrependimento',
		RETORNAR_AO_ESTOQUE: 'Retornar ao estoque', AVARIA: 'Avaria', AGUARDANDO_DESTINACAO: 'Aguardando destinação',
		ENVIADA_AO_CD: 'Enviada ao CD',
		ANVISA: 'Anvisa', FABRICANTE: 'Fabricante',
		EM_QUARENTENA: 'Em quarentena', RECOLHENDO: 'Recolhendo', ENCERRADO: 'Encerrado',
		DEVOLUCAO_AO_CD: 'Devolução ao CD', DESTRUICAO: 'Destruição',
		GERENTE: 'Gerente', CAIXA: 'Caixa'
	};
	const BADGE = {
		ABERTA: 'wa', CONCLUIDA: 'ok', CANCELADA: 'in', ENVIADA_AO_CD: 'bl',
		EM_QUARENTENA: 'ba', RECOLHENDO: 'wa', ENCERRADO: 'ok'
	};
	const doisDigitos = n => String(n).padStart(2, '0');
	return {
		esc,
		nome: v => v == null ? '—' : (NOMES[v] || v),
		badge: v => `<span class="b ${BADGE[v] || 'in'}">${esc(NOMES[v] || v)}</span>`,
		dinheiro: v => v == null ? '—' : moeda.format(Number(v)),
		// "2026-12-08T10:15:30.123" → "08/12/2026 10:15"
		dataHora: v => {
			if (!v) return '—';
			const [d, h] = String(v).split('T');
			const [a, m, di] = d.split('-');
			return `${di}/${m}/${a} ${(h || '').slice(0, 5)}`;
		},
		// "2026-12-08" → "08/12/2026"
		data: v => { if (!v) return '—'; const [a, m, d] = String(v).slice(0, 10).split('-'); return `${d}/${m}/${a}`; },
		// Date → "2026-12-08" (formato dos parâmetros inicio/fim)
		iso: dia => `${dia.getFullYear()}-${doisDigitos(dia.getMonth() + 1)}-${doisDigitos(dia.getDate())}`,
		hoje: () => new Date(),
		diasAtras: n => { const d = new Date(); d.setDate(d.getDate() - n); return d; },
		tabela: (cabecalho, linhas, vazio) => linhas.length
			? `<div class="tw"><table><thead><tr>${cabecalho.map(c => `<th>${esc(c)}</th>`).join('')}</tr></thead><tbody>${linhas.join('')}</tbody></table></div>`
			: `<div class="card mu">${esc(vazio)}</div>`
	};
})();
