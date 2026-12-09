package br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote;

import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/** Porta para o Catálogo: o lote só pode ser de um SKU cadastrado e ATIVO (INV-LOTE-18). */
public interface ConsultaDeSkuExistente {
	boolean existe(SkuId sku);

	boolean ativo(SkuId sku);
}
