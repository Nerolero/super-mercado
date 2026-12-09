package br.edu.cesar.supermercado.aplicacao.catalogo.sku;

import java.math.BigDecimal;

/** Projeção de leitura do SKU (nomes = aliases do JPQL, tipos = campos de SkuJpa). O id é o GTIN. */
public interface SkuResumo {
	String getId();

	String getDescricao();

	String getNcm();

	String getCest();

	String getUnidadeDeMedida();

	String getCategoria();

	String getCategoriaNome();

	BigDecimal getPrecoDeVenda();

	String getSituacao();
}
