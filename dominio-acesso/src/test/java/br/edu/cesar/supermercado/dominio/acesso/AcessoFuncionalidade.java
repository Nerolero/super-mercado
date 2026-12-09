package br.edu.cesar.supermercado.dominio.acesso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import br.edu.cesar.supermercado.dominio.acesso.usuario.Perfil;
import br.edu.cesar.supermercado.dominio.acesso.usuario.Senha;
import br.edu.cesar.supermercado.dominio.acesso.usuario.Usuario;
import br.edu.cesar.supermercado.dominio.acesso.usuario.UsuarioServico;
import br.edu.cesar.supermercado.dominio.compartilhado.UsuarioId;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

/** Passos da funcionalidade Autenticação e Perfis. */
public class AcessoFuncionalidade {
	private final RepositorioDeUsuarios repositorio = new RepositorioDeUsuarios();
	private final UsuarioServico servico = new UsuarioServico(repositorio);

	private Usuario autenticado;
	private RuntimeException excecao;

	@Dado("que existem os usuários:")
	public void queExistemOsUsuarios(List<Map<String, String>> linhas) {
		for (var linha : linhas) {
			repositorio.salvar(new Usuario(new UsuarioId(linha.get("id")), linha.get("login"), linha.get("nome"),
					Perfil.valueOf(linha.get("perfil")), Senha.criar(linha.get("senha")),
					"ATIVO".equals(linha.get("situação"))));
		}
	}

	@Quando("o usuário entra com o login {string} e a senha {string}")
	public void oUsuarioEntra(String login, String senha) {
		autenticado = null;
		tentar(() -> autenticado = servico.autenticar(login, senha));
	}

	@Quando("o gerente cadastra o usuário {string} com o login {string}, o nome {string}, o perfil {string} e a senha {string}")
	public void oGerenteCadastraOUsuario(String id, String login, String nome, String perfil, String senha) {
		tentar(() -> servico.cadastrar(new UsuarioId(id), login, nome, Perfil.valueOf(perfil), senha));
	}

	@Quando("o gerente muda o usuário {string} para o nome {string} e o perfil {string}")
	public void oGerenteMudaOUsuario(String id, String nome, String perfil) {
		tentar(() -> servico.alterar(new UsuarioId(id), nome, Perfil.valueOf(perfil)));
	}

	@Quando("o gerente inativa o usuário {string}")
	public void oGerenteInativaOUsuario(String id) {
		tentar(() -> servico.inativar(new UsuarioId(id)));
	}

	@Quando("o gerente reativa o usuário {string}")
	public void oGerenteReativaOUsuario(String id) {
		tentar(() -> servico.reativar(new UsuarioId(id)));
	}

	@Quando("o gerente redefine a senha do usuário {string} para {string}")
	public void oGerenteRedefineASenha(String id, String senha) {
		tentar(() -> servico.redefinirSenha(new UsuarioId(id), senha));
	}

	@Então("o usuário entra como {string} com o perfil {string}")
	public void oUsuarioEntraComo(String nome, String perfil) {
		assertNotNull(autenticado, "O usuário deveria ter entrado: " + excecao);
		assertEquals(nome, autenticado.getNome());
		assertEquals(Perfil.valueOf(perfil), autenticado.getPerfil());
	}

	@Então("o acesso é recusado com a mensagem {string}")
	public void oAcessoERecusado(String mensagem) {
		assertNotNull(excecao, "A operação deveria ter sido recusada");
		assertEquals(mensagem, excecao.getMessage());
		excecao = null;
	}

	@Então("o usuário {string} fica ativo com o perfil {string}")
	public void oUsuarioFicaAtivo(String id, String perfil) {
		var usuario = repositorio.obter(new UsuarioId(id)).orElseThrow();
		assertTrue(usuario.isAtivo());
		assertEquals(Perfil.valueOf(perfil), usuario.getPerfil());
	}

	private void tentar(Runnable acao) {
		try {
			acao.run();
		} catch (IllegalArgumentException | IllegalStateException | NullPointerException e) {
			excecao = e;
		}
	}
}
