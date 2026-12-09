package br.edu.cesar.supermercado.aplicacao.motoredr;

import java.util.List;
import java.util.Optional;

public interface RegraEdrRepositorioAplicacao {
	/** Regras por nome; situação nula não filtra. */
	List<RegraEdrResumo> pesquisarResumos(String situacao);

	Optional<RegraEdrResumo> obterResumo(String id);

	/** As notificações mais recentes primeiro, no máximo {@code limite}. */
	List<NotificacaoResumo> pesquisarNotificacoes(int limite);
}
