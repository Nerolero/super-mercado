package br.edu.cesar.supermercado.dominio.motoredr.regra;

import java.util.List;
import java.util.Optional;

public interface RegraEdrRepositorio {
	void salvar(RegraEdr regra);

	Optional<RegraEdr> obter(RegraEdrId id);

	List<RegraEdr> pesquisarAtivas(Gatilho gatilho);
}
