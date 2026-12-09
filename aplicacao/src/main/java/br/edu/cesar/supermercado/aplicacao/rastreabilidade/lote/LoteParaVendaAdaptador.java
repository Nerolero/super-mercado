package br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote;

import static org.apache.commons.lang3.Validate.notNull;

import java.util.ArrayList;
import java.util.List;

import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.LoteServico;
import br.edu.cesar.supermercado.dominio.vendas.venda.ConsultaDeLotesParaVenda;
import br.edu.cesar.supermercado.dominio.vendas.venda.LoteParaVenda;

/**
 * Traduz a ordem de saída FEFO (Rastreabilidade) para o que o PDV precisa, sem Vendas conhecer a classe Lote. Só
 * lotes disponíveis para venda entram na ordem de saída (INV-LOTE-2).
 */
public class LoteParaVendaAdaptador implements ConsultaDeLotesParaVenda {
	private final LoteServico loteServico;

	public LoteParaVendaAdaptador(LoteServico loteServico) {
		notNull(loteServico, "O serviço de lotes não pode ser nulo");
		this.loteServico = loteServico;
	}

	@Override
	public List<LoteParaVenda> pesquisarOrdemDeSaida(SkuId sku) {
		var lotes = new ArrayList<LoteParaVenda>();
		// Pattern: Iterator — o PDV percorre a OrdemDeSaida sem ver a coleção nem a regra FEFO
		for (var lote : loteServico.ordemDeSaida(sku)) {
			lotes.add(new LoteParaVenda(lote.getId(), lote.getValidade(), lote.getQuantidade(), true));
		}
		return lotes;
	}
}
