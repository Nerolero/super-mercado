package br.edu.cesar.supermercado.apresentacao.acesso;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.cesar.supermercado.aplicacao.acesso.UsuarioResumo;
import br.edu.cesar.supermercado.aplicacao.acesso.UsuarioServicoAplicacao;

/**
 * Autenticação e Perfis. Login simples (decisão do Tomás): a autenticação confere login e senha e devolve o
 * usuário; a página guarda o perfil no sessionStorage, que só decide o menu. Não há sessão no servidor.
 */
@RestController
@RequestMapping("backend/usuario")
class UsuarioControlador {
	record AutenticacaoFormulario(String login, String senha) {
	}

	record UsuarioFormulario(String login, String nome, String perfil, String senha) {
	}

	record EdicaoFormulario(String nome, String perfil) {
	}

	record SenhaFormulario(String senha) {
	}

	record Id(String id) {
	}

	@Autowired
	UsuarioServicoAplicacao servico;

	@PostMapping("autenticacao")
	UsuarioResumo autenticar(@RequestBody AutenticacaoFormulario formulario) {
		return servico.autenticar(formulario.login(), formulario.senha());
	}

	@GetMapping("pesquisa")
	List<UsuarioResumo> pesquisar() {
		return servico.pesquisar();
	}

	@PostMapping("criacao")
	Id cadastrar(@RequestBody UsuarioFormulario formulario) {
		return new Id(servico.cadastrar(formulario.login(), formulario.nome(), formulario.perfil(),
				formulario.senha()));
	}

	@PostMapping("{id}/salvar")
	void alterar(@PathVariable("id") String id, @RequestBody EdicaoFormulario formulario) {
		servico.alterar(id, formulario.nome(), formulario.perfil());
	}

	@PostMapping("{id}/senha")
	void redefinirSenha(@PathVariable("id") String id, @RequestBody SenhaFormulario formulario) {
		servico.redefinirSenha(id, formulario.senha());
	}

	@PostMapping("{id}/inativacao")
	void inativar(@PathVariable("id") String id) {
		servico.inativar(id);
	}

	@PostMapping("{id}/reativacao")
	void reativar(@PathVariable("id") String id) {
		servico.reativar(id);
	}
}
