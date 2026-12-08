package br.edu.cesar.supermercado.dominio.rastreabilidade.recall;

import java.util.List;

import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/**
 * Lotes do SKU recebidos do CD, para o gerente escolher os afetados pelo recall. Quando o Lote (Luís) ficar
 * pronto, a implementação usa o {@code LoteRepositorio}; até lá, uma implementação em memória.
 */
public interface ConsultaDeLotesDoSku {
	List<LoteDoSku> pesquisarPorSku(SkuId sku);
}
