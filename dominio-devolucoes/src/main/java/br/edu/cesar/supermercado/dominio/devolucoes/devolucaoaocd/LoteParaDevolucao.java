package br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd;

import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/** O que a devolução ao CD precisa saber de um lote de Rastreabilidade: SKU, quantidade e se está em quarentena. */
public record LoteParaDevolucao(LoteId id, SkuId sku, String numero, int quantidade, boolean emQuarentena) {
	public LoteParaDevolucao {
		notNull(id, "O lote não pode ser nulo");
		notNull(sku, "O SKU não pode ser nulo");
		notBlank(numero, "O número do lote não pode ser vazio");
	}
}
