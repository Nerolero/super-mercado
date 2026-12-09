package br.edu.cesar.supermercado.dominio.comercial.preco;

import java.math.BigDecimal;

/**
 * Preço de um SKU vendido de um lote. O preço final é montado embrulhando o {@link PrecoBase} com uma camada
 * {@link PrecoComPromocao} por promoção vigente (primeiro a do SKU, depois a do lote).
 */
// Pattern: Decorator — componente
public interface Preco {
	BigDecimal getValor();

	/** Como o valor foi formado (ex.: "R$ 5.49 − 5% (Semana do Leite)"), para a tela de promoções. */
	String getDescricao();
}
