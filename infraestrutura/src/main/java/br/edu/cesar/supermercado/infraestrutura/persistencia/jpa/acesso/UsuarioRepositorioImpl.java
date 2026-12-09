package br.edu.cesar.supermercado.infraestrutura.persistencia.jpa.acesso;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.edu.cesar.supermercado.aplicacao.acesso.UsuarioRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.acesso.UsuarioResumo;
import br.edu.cesar.supermercado.dominio.acesso.usuario.Perfil;
import br.edu.cesar.supermercado.dominio.acesso.usuario.Senha;
import br.edu.cesar.supermercado.dominio.acesso.usuario.Usuario;
import br.edu.cesar.supermercado.dominio.acesso.usuario.UsuarioRepositorio;
import br.edu.cesar.supermercado.dominio.compartilhado.UsuarioId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "USUARIO")
class UsuarioJpa {
	@Id
	@Column(name = "ID")
	String id;

	@Column(name = "LOGIN")
	String login;

	@Column(name = "NOME")
	String nome;

	@Column(name = "PERFIL")
	String perfil;

	@Column(name = "SENHA_HASH")
	String senhaHash;

	@Column(name = "SENHA_SAL")
	String senhaSal;

	@Column(name = "ATIVO")
	boolean ativo;
}

interface UsuarioJpaRepository extends JpaRepository<UsuarioJpa, String> {
	Optional<UsuarioJpa> findByLogin(String login);

	long countByPerfilAndAtivoTrue(String perfil);

	List<UsuarioJpa> findAllByOrderByNome();
}

@Repository
class UsuarioRepositorioImpl implements UsuarioRepositorio, UsuarioRepositorioAplicacao {
	@Autowired
	UsuarioJpaRepository repositorio;

	@Override
	public void salvar(Usuario usuario) {
		var jpa = new UsuarioJpa();
		jpa.id = usuario.getId().getValor();
		jpa.login = usuario.getLogin();
		jpa.nome = usuario.getNome();
		jpa.perfil = usuario.getPerfil().name();
		jpa.senhaHash = usuario.getSenha().getHash();
		jpa.senhaSal = usuario.getSenha().getSal();
		jpa.ativo = usuario.isAtivo();
		repositorio.save(jpa);
	}

	@Override
	public Optional<Usuario> obter(UsuarioId id) {
		return repositorio.findById(id.getValor()).map(UsuarioRepositorioImpl::paraDominio);
	}

	@Override
	public Optional<Usuario> obterPorLogin(String login) {
		return repositorio.findByLogin(login).map(UsuarioRepositorioImpl::paraDominio);
	}

	@Override
	public long contarGerentesAtivos() {
		return repositorio.countByPerfilAndAtivoTrue(Perfil.GERENTE.name());
	}

	@Override
	public List<UsuarioResumo> pesquisarResumos() {
		return repositorio.findAllByOrderByNome().stream()
				.map(jpa -> new UsuarioResumo(jpa.id, jpa.login, jpa.nome, jpa.perfil, jpa.ativo)).toList();
	}

	@Override
	public boolean existeUsuario() {
		return repositorio.count() > 0;
	}

	private static Usuario paraDominio(UsuarioJpa jpa) {
		return new Usuario(new UsuarioId(jpa.id), jpa.login, jpa.nome, Perfil.valueOf(jpa.perfil),
				new Senha(jpa.senhaHash, jpa.senhaSal), jpa.ativo);
	}
}
