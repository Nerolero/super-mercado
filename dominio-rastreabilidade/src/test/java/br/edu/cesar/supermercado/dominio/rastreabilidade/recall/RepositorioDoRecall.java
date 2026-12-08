package br.edu.cesar.supermercado.dominio.rastreabilidade.recall;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/** Repositório em memória dos cenários de recall; também faz o papel dos lotes de Rastreabilidade. */
class RepositorioDoRecall implements RecallRepositorio, ConsultaDeLotesDoSku {
	final Map<RecallId, Recall> recalls = new HashMap<>();
	final Map<SkuId, List<LoteDoSku>> lotes = new HashMap<>();

	@Override
	public void salvar(Recall recall) {
		recalls.put(recall.getId(), recall);
	}

	@Override
	public Optional<Recall> obter(RecallId id) {
		return Optional.ofNullable(recalls.get(id));
	}

	@Override
	public List<LoteDoSku> pesquisarPorSku(SkuId sku) {
		return lotes.getOrDefault(sku, List.of());
	}

	void adicionar(SkuId sku, LoteDoSku lote) {
		lotes.computeIfAbsent(sku, s -> new ArrayList<>()).add(lote);
	}
}
