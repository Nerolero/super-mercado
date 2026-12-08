package br.edu.cesar.supermercado.dominio.acesso.usuario;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notNull;
import static org.apache.commons.lang3.Validate.validState;

import br.edu.cesar.supermercado.dominio.compartilhado.UsuarioId;

/**
 * Autenticação e Perfis. O Gerente cadastra os usuários e muda perfil e situação.
 * INV-USUARIO-3 O login é único.
 * INV-USUARIO-4 A loja tem sempre ao menos um gerente ativo.
 * INV-USUARIO-5 Usuário inativo não entra; login ou senha errados têm a mesma mensagem.
 */
public class UsuarioServico {
	private final UsuarioRepositorio repositorio;

	public UsuarioServico(UsuarioRepositorio repositorio) {
		notNull(repositorio, "O repositório de usuários não pode ser nulo");
		this.repositorio = repositorio;
	}

	public void cadastrar(UsuarioId id, String login, String nome, Perfil perfil, String senha) {
		notNull(id, "O id do usuário não pode ser nulo");
		var normalizado = Usuario.normalizarLogin(login);
		isTrue(repositorio.obter(id).isEmpty(), "Já existe um usuário com este id");
		isTrue(repositorio.obterPorLogin(normalizado).isEmpty(), "Já existe um usuário com este login");
		repositorio.salvar(new Usuario(id, normalizado, nome, perfil, Senha.criar(senha), true));
	}

	public Usuario autenticar(String login, String senha) {
		if (login == null || login.isBlank()) {
			throw new IllegalArgumentException("Login ou senha inválidos");
		}
		var usuario = repositorio.obterPorLogin(login.trim().toLowerCase())
				.filter(encontrado -> encontrado.senhaConfere(senha))
				.orElseThrow(() -> new IllegalArgumentException("Login ou senha inválidos"));
		validState(usuario.isAtivo(), "Usuário inativo");
		return usuario;
	}

	public void alterar(UsuarioId id, String nome, Perfil perfil) {
		var usuario = obter(id);
		if (usuario.gerenteAtivo() && perfil != Perfil.GERENTE) {
			exigirOutroGerenteAtivo();
		}
		usuario.setNome(nome);
		usuario.setPerfil(perfil);
		repositorio.salvar(usuario);
	}

	public void redefinirSenha(UsuarioId id, String novaSenha) {
		var usuario = obter(id);
		usuario.setSenha(Senha.criar(novaSenha));
		repositorio.salvar(usuario);
	}

	public void inativar(UsuarioId id) {
		var usuario = obter(id);
		if (usuario.gerenteAtivo()) {
			exigirOutroGerenteAtivo();
		}
		usuario.inativar();
		repositorio.salvar(usuario);
	}

	public void reativar(UsuarioId id) {
		var usuario = obter(id);
		usuario.reativar();
		repositorio.salvar(usuario);
	}

	private void exigirOutroGerenteAtivo() {
		validState(repositorio.contarGerentesAtivos() > 1, "A loja precisa de ao menos um gerente ativo");
	}

	private Usuario obter(UsuarioId id) {
		notNull(id, "O id do usuário não pode ser nulo");
		return repositorio.obter(id).orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));
	}
}
