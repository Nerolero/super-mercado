package br.edu.cesar.supermercado.aplicacao.vendas;

import java.math.BigDecimal;

public record ItemVendaResumo(String sku, String lote, String descricao, int quantidade, BigDecimal precoFinal,
		BigDecimal subtotal) {
}
