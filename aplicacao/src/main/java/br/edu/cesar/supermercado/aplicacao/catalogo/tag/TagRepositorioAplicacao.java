package br.edu.cesar.supermercado.aplicacao.catalogo.tag;

import java.util.List;
import java.util.Optional;

public interface TagRepositorioAplicacao {
	/** Tags base primeiro, depois as customizadas, em ordem alfabética. */
	List<TagResumo> pesquisarResumos();

	Optional<TagResumo> obterResumo(String id);
}
