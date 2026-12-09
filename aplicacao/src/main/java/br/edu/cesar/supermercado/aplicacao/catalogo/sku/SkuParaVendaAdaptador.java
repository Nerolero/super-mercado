package br.edu.cesar.supermercado.aplicacao.catalogo.sku;

import static org.apache.commons.lang3.Validate.notNull;

import java.util.Optional;

import br.edu.cesar.supermercado.dominio.catalogo.sku.SituacaoSku;
import br.edu.cesar.supermercado.dominio.catalogo.sku.SkuRepositorio;
import br.edu.cesar.supermercado.dominio.compartilhado.Gtin;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.vendas.venda.ConsultaDeSkuParaVenda;
import br.edu.cesar.supermercado.dominio.vendas.venda.SkuParaVenda;

/** Traduz o Sku (Catálogo) para o que o PDV precisa. O id do SKU é o próprio GTIN (D75). */
public class SkuParaVendaAdaptador implements ConsultaDeSkuParaVenda {
	private final SkuRepositorio skus;

	public SkuParaVendaAdaptador(SkuRepositorio skus) {
		notNull(skus, "O repositório de SKUs não pode ser nulo");
		this.skus = skus;
	}

	@Override
	public Optional<SkuParaVenda> obterPorGtin(Gtin gtin) {
		notNull(gtin, "O GTIN não pode ser nulo");
		return skus.obter(new SkuId(gtin.getNumero())).map(
				sku -> new SkuParaVenda(sku.getId(), sku.getDescricao(), sku.getSituacao() == SituacaoSku.ATIVO));
	}
}
