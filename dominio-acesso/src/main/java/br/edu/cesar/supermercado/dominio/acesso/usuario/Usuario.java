package br.edu.cesar.supermercado.dominio.acesso.usuario;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

import br.edu.cesar.supermercado.dominio.compartilhado.UsuarioId;

/**
 * Usuário (raiz do agregado): quem entra no sistema, com um perfil (Gerente ou Operador de Caixa).
 * Usuário não é excluído, é inativado (preserva quem abriu cada venda).
 * INV-USUARIO-1 O login tem de 3 a 30 caracteres: letras minúsculas, números, ponto, hífen ou sublinhado.
 */
public class Usuario {
	private final UsuarioId id;
	private final String login;
	private String nome;
	private Perfil perfil;
	private Senha senha;
	private boolean ativo;

	public Usuario(UsuarioId id, String login, String nome, Perfil perfil, Senha senha, boolean ativo) {
		notNull(id, "O id do usuário não pode ser nulo");
		this.id = id;
		this.login = normalizarLogin(login);
		setNome(nome);
		setPerfil(perfil);
		setSenha(senha);
		this.ativo = ativo;
	}

	/** Login sem espaços e em minúsculas, para comparar sem diferenciar maiúsculas. */
	public static String normalizarLogin(String login) {
		notBlank(login, "Informe o login");
		var normalizado = login.trim().toLowerCase();
		isTrue(normalizado.matches("[a-z0-9._-]{3,30}"),
				"O login deve ter de 3 a 30 letras, números, ponto, hífen ou sublinhado");
		return normalizado;
	}

	public void setNome(String nome) {
		notBlank(nome, "Informe o nome do usuário");
		this.nome = nome.trim();
	}

	public void setPerfil(Perfil perfil) {
		notNull(perfil, "Escolha o perfil do usuário");
		this.perfil = perfil;
	}

	public void setSenha(Senha senha) {
		notNull(senha, "Informe a senha");
		this.senha = senha;
	}

	public boolean senhaConfere(String texto) {
		return senha.confere(texto);
	}

	public void inativar() {
		ativo = false;
	}

	public void reativar() {
		ativo = true;
	}

	public boolean gerenteAtivo() {
		return ativo && perfil == Perfil.GERENTE;
	}

	public UsuarioId getId() {
		return id;
	}

	public String getLogin() {
		return login;
	}

	public String getNome() {
		return nome;
	}

	public Perfil getPerfil() {
		return perfil;
	}

	public Senha getSenha() {
		return senha;
	}

	public boolean isAtivo() {
		return ativo;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof Usuario outro && id.equals(outro.id);
	}

	@Override
	public int hashCode() {
		return id.hashCode();
	}

	@Override
	public String toString() {
		return login;
	}
}
