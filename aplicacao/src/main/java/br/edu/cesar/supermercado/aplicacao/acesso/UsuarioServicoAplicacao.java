package br.edu.cesar.supermercado.aplicacao.acesso;

import static org.apache.commons.lang3.Validate.notNull;

import java.util.List;

import br.edu.cesar.supermercado.aplicacao.Identificadores;
import br.edu.cesar.supermercado.dominio.acesso.usuario.Perfil;
import br.edu.cesar.supermercado.dominio.acesso.usuario.UsuarioServico;
import br.edu.cesar.supermercado.dominio.compartilhado.UsuarioId;

/** Autenticação e Perfis. */
public class UsuarioServicoAplicacao {
	private final UsuarioServico servico;
	private final UsuarioRepositorioAplicacao repositorio;

	public UsuarioServicoAplicacao(UsuarioServico servico, UsuarioRepositorioAplicacao repositorio) {
		notNull(servico, "O serviço de usuários não pode ser nulo");
		notNull(repositorio, "O repositório de consulta de usuários não pode ser nulo");
		this.servico = servico;
		this.repositorio = repositorio;
	}

	public UsuarioResumo autenticar(String login, String senha) {
		var usuario = servico.autenticar(login, senha);
		return new UsuarioResumo(usuario.getId().getValor(), usuario.getLogin(), usuario.getNome(),
				usuario.getPerfil().name(), usuario.isAtivo());
	}

	public String cadastrar(String login, String nome, String perfil, String senha) {
		notNull(perfil, "Escolha o perfil do usuário");
		var id = Identificadores.novo("U");
		servico.cadastrar(new UsuarioId(id), login, nome, Perfil.valueOf(perfil), senha);
		return id;
	}

	/** Cria o primeiro gerente quando o banco ainda não tem usuários. */
	public void garantirGerenteInicial(String login, String nome, String senha) {
		if (!repositorio.existeUsuario()) {
			servico.cadastrar(new UsuarioId("U-0001"), login, nome, Perfil.GERENTE, senha);
		}
	}

	public void alterar(String id, String nome, String perfil) {
		notNull(perfil, "Escolha o perfil do usuário");
		servico.alterar(new UsuarioId(id), nome, Perfil.valueOf(perfil));
	}

	public void redefinirSenha(String id, String senha) {
		servico.redefinirSenha(new UsuarioId(id), senha);
	}

	public void inativar(String id) {
		servico.inativar(new UsuarioId(id));
	}

	public void reativar(String id) {
		servico.reativar(new UsuarioId(id));
	}

	public List<UsuarioResumo> pesquisar() {
		return repositorio.pesquisarResumos();
	}
}
