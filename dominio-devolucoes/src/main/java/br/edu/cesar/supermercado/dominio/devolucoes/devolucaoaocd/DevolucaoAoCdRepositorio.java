package br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd;

import java.util.List;
import java.util.Optional;

public interface DevolucaoAoCdRepositorio {
	void salvar(DevolucaoAoCd devolucao);

	Optional<DevolucaoAoCd> obter(DevolucaoAoCdId id);

	List<DevolucaoAoCd> pesquisarAbertas();
}
