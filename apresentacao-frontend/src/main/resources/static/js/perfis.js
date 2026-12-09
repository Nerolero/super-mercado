// Autenticação e Perfis (Tomás): cadastro de usuários pelo Gerente. Usa backend/usuario/*.
(function () {
	const $ = s => document.querySelector(s);
	const formulario = $('#formulario');
	let usuarios = [];
	let editando = null;

	async function carregar() {
		usuarios = await api.obter('backend/usuario/pesquisa');
		$('#lista').innerHTML = fmt.tabela(['Nome', 'Login', 'Perfil', 'Situação', ''], usuarios.map(u => `<tr>
			<td>${fmt.esc(u.nome)}</td><td>${fmt.esc(u.login)}</td><td>${fmt.nome(u.perfil)}</td>
			<td>${u.ativo ? '<span class="b ok">Ativo</span>' : '<span class="b in">Inativo</span>'}</td>
			<td><button class="btn" data-editar="${fmt.esc(u.id)}">Editar</button>
				<button class="btn" data-senha="${fmt.esc(u.id)}">Redefinir senha</button>
				${u.ativo ? `<button class="btn d" data-inativar="${fmt.esc(u.id)}">Inativar</button>`
					: `<button class="btn" data-reativar="${fmt.esc(u.id)}">Reativar</button>`}</td></tr>`), 'Nenhum usuário');
	}

	function abrir(usuario) {
		editando = usuario;
		formulario.reset();
		formulario.hidden = false;
		$('#titulo-formulario').textContent = usuario ? `Editar ${usuario.login}` : 'Novo usuário';
		formulario.elements.login.disabled = !!usuario;
		formulario.elements.senha.disabled = !!usuario;
		formulario.elements.senha.required = !usuario;
		if (usuario) {
			formulario.elements.nome.value = usuario.nome;
			formulario.elements.login.value = usuario.login;
			formulario.elements.perfil.value = usuario.perfil;
		}
	}

	$('#novo').addEventListener('click', () => abrir(null));
	$('#fechar-formulario').addEventListener('click', () => { formulario.hidden = true; });

	formulario.addEventListener('submit', async e => {
		e.preventDefault();
		const f = formulario.elements;
		if (editando) {
			await api.executar(`backend/usuario/${encodeURIComponent(editando.id)}/salvar`, { nome: f.nome.value, perfil: f.perfil.value });
			api.sucesso('Usuário salvo');
		} else {
			await api.executar('backend/usuario/criacao', { login: f.login.value, nome: f.nome.value, perfil: f.perfil.value, senha: f.senha.value });
			api.sucesso('Usuário cadastrado');
		}
		formulario.hidden = true;
		await carregar();
	});

	$('#lista').addEventListener('click', async e => {
		const { editar, senha, inativar, reativar } = e.target.dataset;
		if (editar) return abrir(usuarios.find(u => u.id === editar));
		if (senha) {
			const nova = prompt('Nova senha (ao menos 6 caracteres):');
			if (!nova) return;
			await api.executar(`backend/usuario/${encodeURIComponent(senha)}/senha`, { senha: nova });
			api.sucesso('Senha redefinida');
		} else if (inativar) {
			await api.executar(`backend/usuario/${encodeURIComponent(inativar)}/inativacao`);
			api.sucesso('Usuário inativado');
		} else if (reativar) {
			await api.executar(`backend/usuario/${encodeURIComponent(reativar)}/reativacao`);
			api.sucesso('Usuário reativado');
		} else return;
		await carregar();
	});

	carregar();
})();
