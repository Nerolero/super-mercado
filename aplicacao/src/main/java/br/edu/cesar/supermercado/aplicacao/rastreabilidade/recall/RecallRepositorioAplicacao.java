package br.edu.cesar.supermercado.aplicacao.rastreabilidade.recall;

import java.util.List;

public interface RecallRepositorioAplicacao {
	/** Mais recentes primeiro. */
	List<RecallResumo> pesquisarResumos();
}
