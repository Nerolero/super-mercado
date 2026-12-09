package br.edu.cesar.supermercado.aplicacao.motoredr;

import java.time.LocalDateTime;

/** Notificação ao gerente (projeção, nomes = aliases do JPQL). */
public interface NotificacaoResumo {
	LocalDateTime getCriadaEm();

	String getTipo();

	String getTexto();

	String getSku();

	String getLote();
}
