package br.edu.cesar.supermercado.dominio.vendas.venda;

import java.util.Optional;

/**
 * Porta para o Catálogo (Luís): encontra o SKU pelo GTIN lido no caixa. Enquanto o Catálogo não fica pronto,
 * a infraestrutura usa uma implementação em memória.
 */
public interface ConsultaDeSkuParaVenda {
	Optional<SkuParaVenda> obterPorGtin(Gtin gtin);
}
