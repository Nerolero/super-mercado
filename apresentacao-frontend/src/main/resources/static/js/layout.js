// Layout comum: barra lateral (menu) + barra do topo, extraídos do protótipo.
// Uso: <body data-pagina="lotes" data-titulo="Lotes" data-caminho="Rastreabilidade › Lotes">
//      <script src="js/layout.js"></script> no fim do <body>; o conteúdo da página vai para a área principal.
(function () {
	// Uma página por funcionalidade oficial (docs/dominio.md §5), agrupadas por contexto.
	const MENU = [
		// ['Gerente'],
		// ['dashboard', 'Dashboard', 'Dashboard do Gerente'],  // Luís: reativar quando a página existir
		['Catálogo'],
		['produtos', 'Produtos', 'Gerenciar Produtos'],
		// ['tags', 'Tags', 'Gerenciar Tags'],  // William: reativar quando a página existir
		['Rastreabilidade'],
		['lotes', 'Lotes', 'Gerenciar Lotes'],
		// ['recebimento', 'Recebimento de carga', 'Recebimento de Carga'],  // Luís: reativar quando a página existir
		['inventario', 'Inventário', 'Controle de Inventário', 'lotes'], // 4º campo: página onde a tela está
		['recall', 'Recall', 'Gerenciar Recall'],
		// ['Reposição'],
		// ['reposicao', 'Painel de reposição', 'Painel de Reposição'],  // Luís: reativar quando a página existir
		// ['Comercial'],
		// ['promocoes', 'Promoções', 'Gerenciar Promoções'],  // William: reativar quando a página existir
		['Motor EDR'],
		// ['regras', 'Regras', 'Motor EDR (Gerenciar Regras)'],  // William: reativar quando a página existir
		// ['simulador', 'Simulador de regras', 'Simulador de Regras'],  // William: reativar quando a página existir
		// ['avaliacao', 'Avaliação automática', 'Motor de Avaliação Automática'],  // William: reativar quando a página existir
		['auditoria', 'Auditoria do EDR', 'Auditoria do EDR'],
		['Vendas'],
		['pdv', 'PDV (frente de caixa)', 'PDV Frente de Caixa'],
		['relatorios', 'Relatórios', 'Consultar Relatórios'],
		['Devoluções'],
		['devolucoes-cd', 'Devoluções ao CD', 'Gerenciar Devoluções ao CD (B2B)'],
		['devolucoes-cliente', 'Devoluções de cliente', 'Gerenciar Devoluções de Cliente (B2C)'],
		['Acesso'],
		['perfis', 'Perfis', 'Autenticação e Perfis']
	];

	// Perfil escolhido no login (index.html). O Caixa só acessa o PDV (decisoes D20).
	const perfil = sessionStorage.getItem('perfil') || 'Gerente';
	const visivel = perfil === 'Caixa' ? MENU.filter(m => m[0] === 'pdv') : MENU;

	const esc = s => String(s).replace(/[&<>"]/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]));
	const body = document.body;
	const pagina = body.dataset.pagina || '';
	const hoje = new Date().toLocaleDateString('pt-BR', { weekday: 'short', day: '2-digit', month: '2-digit', year: 'numeric' });

	const menu = '<div class="logo">📦 Supermercado Cooperado</div>' + visivel.map(m => m.length === 1
		? `<h6>${esc(m[0])}</h6>`
		: `<a href="${m[3] || m[0]}.html" title="${esc(m[2])}"${m[0] === pagina ? ' class="on"' : ''}>${esc(m[1])}</a>`).join('');

	const shell = document.createElement('div');
	shell.id = 'shell';
	shell.innerHTML = `<aside id="menu">${menu}</aside>
<main>
<div class="top"><div><h1 id="tt">${esc(body.dataset.titulo || '')}</h1><small id="cr">${esc(body.dataset.caminho || '')}</small></div><div class="sp"></div>
<span class="today">Hoje: ${esc(hoje)}</span><span class="av">${esc(perfil)}</span><a class="btn" href="index.html" id="sair">Sair</a></div>
<div id="views"></div>
</main>`;

	// Move o conteúdo da página (exceto scripts) para a área principal.
	const views = shell.querySelector('#views');
	[...body.childNodes].filter(n => n.nodeName !== 'SCRIPT').forEach(n => views.appendChild(n));
	body.prepend(shell);
	shell.querySelector('#sair').addEventListener('click', () => sessionStorage.removeItem('perfil'));
})();
