package br.edu.cesar.supermercado.dominio.rastreabilidade.infraestrutura.persistencia.memoria;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.Lote;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.LoteRepositorio;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.SituacaoLote;

/** Repositório em memória dos testes BDD do contexto Rastreabilidade. */
public class Repositorio implements LoteRepositorio {
	private final Map<LoteId, Lote> lotes = new HashMap<>();

	@Override
	public void salvar(Lote lote) {
		lotes.put(lote.getId(), lote);
	}

	@Override
	public Optional<Lote> obter(LoteId id) {
		return Optional.ofNullable(lotes.get(id));
	}

	@Override
	public boolean existePorNumero(String numero, SkuId sku) {
		return lotes.values().stream().anyMatch(l -> l.getNumero().equals(numero) && l.getSku().equals(sku));
	}

	@Override
	public List<Lote> pesquisarPorSku(SkuId sku) {
		return new ArrayList<>(lotes.values().stream().filter(l -> l.getSku().equals(sku)).toList());
	}

	@Override
	public List<Lote> pesquisarEmQuarentena() {
		return new ArrayList<>(
				lotes.values().stream().filter(l -> l.getSituacaoRegistrada() == SituacaoLote.EM_QUARENTENA).toList());
	}
}
