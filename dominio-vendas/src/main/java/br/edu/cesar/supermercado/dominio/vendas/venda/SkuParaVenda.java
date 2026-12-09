package br.edu.cesar.supermercado.dominio.vendas.venda;

import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/** O que o PDV precisa saber de um SKU do Catálogo: id, descrição e se está ATIVO (SKU inativo não é vendido). */
public record SkuParaVenda(SkuId id, String descricao, boolean ativo) {
	public SkuParaVenda {
		notNull(id, "O SKU não pode ser nulo");
		notBlank(descricao, "A descrição do SKU não pode ser vazia");
	}
}
