package br.edu.cesar.supermercado.dominio.vendas.venda;

import java.util.Optional;

import br.edu.cesar.supermercado.dominio.compartilhado.Gtin;

/**
 * Porta para o Catálogo (Luís): encontra o SKU pelo GTIN lido no caixa. Implementada por
 * {@code SkuParaVendaAdaptador} (aplicação), sobre o {@code SkuRepositorio}.
 */
public interface ConsultaDeSkuParaVenda {
	Optional<SkuParaVenda> obterPorGtin(Gtin gtin);
}
