package br.edu.cesar.supermercado.dominio.vendas.venda;

import java.util.List;

import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/**
 * Porta para Rastreabilidade (Luís): os lotes do SKU na ordem de saída FEFO ({@code OrdemDeSaida}), do que
 * vence primeiro ao que vence por último. Enquanto Rastreabilidade não fica pronta, a infraestrutura usa uma
 * implementação em memória.
 */
public interface ConsultaDeLotesParaVenda {
	List<LoteParaVenda> pesquisarOrdemDeSaida(SkuId sku);
}
