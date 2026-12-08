package br.edu.cesar.supermercado.dominio.vendas.venda;

import java.math.BigDecimal;
import java.time.LocalDate;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/**
 * Porta para o Comercial (William): o preço final ({@code Preco}, Decorator) do SKU vendido daquele lote, já
 * com as promoções vigentes no dia. Enquanto o Comercial não fica pronto, a infraestrutura usa uma
 * implementação em memória.
 */
public interface ConsultaDePrecoFinal {
	BigDecimal obter(SkuId sku, LoteId lote, LocalDate dia);
}
