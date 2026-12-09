package br.edu.cesar.supermercado.aplicacao.comercial;

import static org.apache.commons.lang3.Validate.notNull;

import java.math.BigDecimal;
import java.util.Optional;

import br.edu.cesar.supermercado.dominio.catalogo.sku.Sku;
import br.edu.cesar.supermercado.dominio.catalogo.sku.SkuRepositorio;
import br.edu.cesar.supermercado.dominio.comercial.preco.ConsultaDePrecoDeVenda;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/** Lê o preço de venda cadastrado no Sku (Catálogo, Luís) para o PrecoBase. */
public class PrecoDeVendaAdaptador implements ConsultaDePrecoDeVenda {
	private final SkuRepositorio skus;

	public PrecoDeVendaAdaptador(SkuRepositorio skus) {
		notNull(skus, "O repositório de SKUs não pode ser nulo");
		this.skus = skus;
	}

	@Override
	public Optional<BigDecimal> obter(SkuId sku) {
		return skus.obter(sku).map(Sku::getPrecoDeVenda);
	}
}
