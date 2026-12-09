package br.edu.cesar.supermercado.dominio.acesso;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import br.edu.cesar.supermercado.dominio.acesso.usuario.Usuario;
import br.edu.cesar.supermercado.dominio.acesso.usuario.UsuarioRepositorio;
import br.edu.cesar.supermercado.dominio.compartilhado.UsuarioId;

class RepositorioDeUsuarios implements UsuarioRepositorio {
	final Map<UsuarioId, Usuario> usuarios = new LinkedHashMap<>();

	@Override
	public void salvar(Usuario usuario) {
		usuarios.put(usuario.getId(), usuario);
	}

	@Override
	public Optional<Usuario> obter(UsuarioId id) {
		return Optional.ofNullable(usuarios.get(id));
	}

	@Override
	public Optional<Usuario> obterPorLogin(String login) {
		return usuarios.values().stream().filter(u -> u.getLogin().equals(login)).findFirst();
	}

	@Override
	public long contarGerentesAtivos() {
		return usuarios.values().stream().filter(Usuario::gerenteAtivo).count();
	}
}
