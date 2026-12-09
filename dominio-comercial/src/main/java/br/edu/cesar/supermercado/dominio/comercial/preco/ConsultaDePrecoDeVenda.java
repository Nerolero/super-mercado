package br.edu.cesar.supermercado.dominio.comercial.preco;

import java.math.BigDecimal;
import java.util.Optional;

import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/** Porta para o Catálogo (Luís): o preço de venda cadastrado no SKU. */
public interface ConsultaDePrecoDeVenda {
	Optional<BigDecimal> obter(SkuId sku);
}
