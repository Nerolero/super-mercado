// Guarda das páginas (Autenticação e Perfis, Tomás). Incluir ANTES de js/layout.js.
// Sem login volta para index.html; o Caixa só acessa o PDV (decisoes D20).
// Login simples: o perfil no sessionStorage só decide o menu e as páginas, não é segurança do servidor.
(function () {
	const perfil = sessionStorage.getItem('perfil');
	const pagina = document.body.dataset.pagina || '';
	if (!perfil) location.replace('index.html');
	else if (perfil === 'Caixa' && pagina !== 'pdv') location.replace('pdv.html');
})();
