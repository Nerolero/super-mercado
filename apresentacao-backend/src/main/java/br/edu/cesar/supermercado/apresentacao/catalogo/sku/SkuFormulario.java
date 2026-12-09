package br.edu.cesar.supermercado.apresentacao.catalogo.sku;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import br.edu.cesar.supermercado.aplicacao.catalogo.categoria.CategoriaResumo;
import br.edu.cesar.supermercado.dominio.catalogo.sku.UnidadeDeMedida;

/** Formulário de cadastro e edição do SKU, com as listas de apoio (categorias fixas e unidades do domínio). */
public record SkuFormulario(SkuDto sku, List<CategoriaResumo> categorias, List<UnidadeDeMedida> unidades) {
	public static class SkuDto {
		public String gtin;
		public String descricao;
		public String ncm;
		public String cest;
		public UnidadeDeMedida unidadeDeMedida;
		public String categoria;
		public List<String> tags = new ArrayList<>();
		public BigDecimal precoDeVenda;
		public String situacao;
	}
}
