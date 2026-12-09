package br.edu.cesar.supermercado.infraestrutura.provisorio;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import br.edu.cesar.supermercado.dominio.catalogo.sku.Sku;
import br.edu.cesar.supermercado.dominio.catalogo.sku.SkuRepositorio;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.vendas.venda.ConsultaDePrecoFinal;

/**
 * PROVISÓRIO até o Comercial (William) terminar: o preço final é o preço de venda do SKU cadastrado no Catálogo,
 * sem promoção nem desconto por validade. Quando o {@code Preco} (Decorator) do William existir, apague esta classe.
 */
@Component
class PrecoFinalProvisorio implements ConsultaDePrecoFinal {
	@Autowired
	SkuRepositorio skus;

	@Override
	public BigDecimal obter(SkuId sku, LoteId lote, LocalDate dia) {
		return skus.obter(sku).map(Sku::getPrecoDeVenda)
				.orElseThrow(() -> new IllegalStateException("SKU sem preço de venda: " + sku.getValor()));
	}
}
