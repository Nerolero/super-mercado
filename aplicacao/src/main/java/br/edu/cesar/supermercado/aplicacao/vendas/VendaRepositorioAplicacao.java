package br.edu.cesar.supermercado.aplicacao.vendas;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface VendaRepositorioAplicacao {
	Optional<VendaResumo> obterResumo(String id);

	/** Vendas abertas no período [inicio, fim). */
	List<VendaResumo> pesquisarPorPeriodo(LocalDateTime inicio, LocalDateTime fim);
}
