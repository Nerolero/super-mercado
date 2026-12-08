package br.edu.cesar.supermercado.dominio.rastreabilidade.recall;

import java.util.Optional;

public interface RecallRepositorio {
	void salvar(Recall recall);

	Optional<Recall> obter(RecallId id);
}
