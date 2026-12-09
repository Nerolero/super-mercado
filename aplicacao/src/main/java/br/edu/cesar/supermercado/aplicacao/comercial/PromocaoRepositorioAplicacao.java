package br.edu.cesar.supermercado.aplicacao.comercial;

import java.util.List;
import java.util.Optional;

public interface PromocaoRepositorioAplicacao {
	/** Mais recentes (início) primeiro; situação nula não filtra. */
	List<PromocaoResumo> pesquisarResumos(String situacao);

	Optional<PromocaoResumo> obterResumo(String id);
}
