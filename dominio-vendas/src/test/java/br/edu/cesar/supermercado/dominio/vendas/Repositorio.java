package br.edu.cesar.supermercado.dominio.vendas;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.compartilhado.VendaId;
import br.edu.cesar.supermercado.dominio.vendas.venda.ConsultaDeLotesParaVenda;
import br.edu.cesar.supermercado.dominio.vendas.venda.ConsultaDePrecoFinal;
import br.edu.cesar.supermercado.dominio.vendas.venda.ConsultaDeSkuParaVenda;
import br.edu.cesar.supermercado.dominio.compartilhado.Gtin;
import br.edu.cesar.supermercado.dominio.vendas.venda.LoteParaVenda;
import br.edu.cesar.supermercado.dominio.vendas.venda.SkuParaVenda;
import br.edu.cesar.supermercado.dominio.vendas.venda.Venda;
import br.edu.cesar.supermercado.dominio.vendas.venda.VendaRepositorio;

/**
 * Repositório em memória dos cenários BDD: guarda as vendas e faz o papel do Catálogo, de Rastreabilidade e
 * do Comercial (implementações simples das interfaces dos outros contextos).
 */
class Repositorio implements VendaRepositorio, ConsultaDeSkuParaVenda, ConsultaDeLotesParaVenda, ConsultaDePrecoFinal {
	record LoteDoSku(SkuId sku, LoteParaVenda lote) {
	}

	final Map<VendaId, Venda> vendas = new HashMap<>();
	final Map<Gtin, SkuParaVenda> skus = new HashMap<>();
	final List<LoteDoSku> lotes = new ArrayList<>();
	final Map<LoteId, BigDecimal> precos = new HashMap<>();

	@Override
	public void salvar(Venda venda) {
		vendas.put(venda.getId(), venda);
	}

	@Override
	public Optional<Venda> obter(VendaId id) {
		return Optional.ofNullable(vendas.get(id));
	}

	@Override
	public Optional<SkuParaVenda> obterPorGtin(Gtin gtin) {
		return Optional.ofNullable(skus.get(gtin));
	}

	@Override
	public List<LoteParaVenda> pesquisarOrdemDeSaida(SkuId sku) {
		return lotes.stream().filter(l -> l.sku().equals(sku)).map(LoteDoSku::lote).toList();
	}

	@Override
	public BigDecimal obter(SkuId sku, LoteId lote, LocalDate dia) {
		return precos.get(lote);
	}

	void alterarLote(LoteId id, LocalDate validade, int quantidade, boolean ativo) {
		for (int i = 0; i < lotes.size(); i++) {
			var atual = lotes.get(i);
			if (atual.lote().id().equals(id)) {
				lotes.set(i, new LoteDoSku(atual.sku(), new LoteParaVenda(id, validade, quantidade, ativo)));
			}
		}
	}
}
