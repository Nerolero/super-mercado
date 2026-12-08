package br.edu.cesar.supermercado.aplicacao.acesso;

/** Usuário para a tela; nunca leva a senha. */
public record UsuarioResumo(String id, String login, String nome, String perfil, boolean ativo) {
}
