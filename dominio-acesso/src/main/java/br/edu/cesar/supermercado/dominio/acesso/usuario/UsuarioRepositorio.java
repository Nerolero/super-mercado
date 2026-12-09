package br.edu.cesar.supermercado.dominio.acesso.usuario;

import java.util.Optional;

import br.edu.cesar.supermercado.dominio.compartilhado.UsuarioId;

public interface UsuarioRepositorio {
	void salvar(Usuario usuario);

	Optional<Usuario> obter(UsuarioId id);

	Optional<Usuario> obterPorLogin(String login);

	long contarGerentesAtivos();
}
