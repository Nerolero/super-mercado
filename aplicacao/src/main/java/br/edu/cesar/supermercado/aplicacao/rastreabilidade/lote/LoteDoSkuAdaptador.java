package br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote;

import static org.apache.commons.lang3.Validate.notNull;

import java.util.ArrayList;
import java.util.List;

import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.LoteServico;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.ConsultaDeLotesDoSku;
import br.edu.cesar.supermercado.dominio.rastreabilidade.recall.LoteDoSku;

/** Lotes do SKU que o gerente pode pôr no recall: os disponíveis para venda, na ordem de saída FEFO. */
public class LoteDoSkuAdaptador implements ConsultaDeLotesDoSku {
	private final LoteServico loteServico;

	public LoteDoSkuAdaptador(LoteServico loteServico) {
		notNull(loteServico, "O serviço de lotes não pode ser nulo");
		this.loteServico = loteServico;
	}

	@Override
	public List<LoteDoSku> pesquisarPorSku(SkuId sku) {
		var lotes = new ArrayList<LoteDoSku>();
		for (var lote : loteServico.ordemDeSaida(sku)) {
			lotes.add(new LoteDoSku(lote.getId(), lote.getNumero(), lote.getValidade(), lote.getQuantidade()));
		}
		return lotes;
	}
}
