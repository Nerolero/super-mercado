package br.edu.cesar.supermercado.infraestrutura.provisorio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.vendas.venda.ConsultaDePrecoFinal;
import br.edu.cesar.supermercado.dominio.vendas.venda.ConsultaDeSkuParaVenda;
import br.edu.cesar.supermercado.dominio.vendas.venda.Gtin;
import br.edu.cesar.supermercado.dominio.vendas.venda.SkuParaVenda;

/**
 * PROVISÓRIO até o Catálogo (Luís) e o Comercial (William) terminarem: SKUs de exemplo e preço final igual ao
 * preço de venda do SKU (sem promoção nem desconto por validade).
 */
@Component
class CatalogoEmMemoria implements ConsultaDeSkuParaVenda, ConsultaDePrecoFinal {
	record SkuDeExemplo(String id, String gtin, String descricao, BigDecimal precoDeVenda) {
	}

	static final List<SkuDeExemplo> SKUS = List.of(
			new SkuDeExemplo("SKU-001", "7890000000011", "Leite integral 1L", new BigDecimal("5.49")),
			new SkuDeExemplo("SKU-002", "7890000000028", "Arroz branco 5kg", new BigDecimal("27.90")),
			new SkuDeExemplo("SKU-003", "7890000000035", "Feijão carioca 1kg", new BigDecimal("8.99")),
			new SkuDeExemplo("SKU-004", "7890000000042", "Café torrado 500g", new BigDecimal("18.50")),
			new SkuDeExemplo("SKU-005", "7890000000059", "Iogurte natural 170g", new BigDecimal("3.29")));

	@Override
	public Optional<SkuParaVenda> obterPorGtin(Gtin gtin) {
		return SKUS.stream().filter(s -> s.gtin().equals(gtin.getValor())).findFirst()
				.map(s -> new SkuParaVenda(new SkuId(s.id()), s.descricao(), true));
	}

	@Override
	public BigDecimal obter(SkuId sku, LoteId lote, LocalDate dia) {
		return SKUS.stream().filter(s -> s.id().equals(sku.getValor())).findFirst().map(SkuDeExemplo::precoDeVenda)
				.orElseThrow(() -> new IllegalStateException("SKU sem preço de venda: " + sku.getValor()));
	}
}
