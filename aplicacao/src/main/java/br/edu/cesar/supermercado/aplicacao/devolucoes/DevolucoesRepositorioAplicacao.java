package br.edu.cesar.supermercado.aplicacao.devolucoes;

import java.time.LocalDateTime;
import java.util.List;

public interface DevolucoesRepositorioAplicacao {
	/** Mais recentes primeiro. */
	List<DevolucaoDeClienteResumo> pesquisarDevolucoesDeCliente();

	/** Registradas no período [inicio, fim). */
	List<DevolucaoDeClienteResumo> pesquisarDevolucoesDeCliente(LocalDateTime inicio, LocalDateTime fim);

	/** Mais recentes primeiro. */
	List<DevolucaoAoCdResumo> pesquisarDevolucoesAoCd();
}
