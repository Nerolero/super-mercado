package br.edu.cesar.supermercado.aplicacao.relatorios;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record RelatorioDeVendas(LocalDate inicio, LocalDate fim, int vendasConcluidas, int vendasCanceladas,
		BigDecimal total, BigDecimal ticketMedio, List<TotalPorForma> porFormaDePagamento, List<TotalPorDia> porDia,
		List<SkuVendido> skusMaisVendidos) {

	public record TotalPorForma(String formaPagamento, int vendas, BigDecimal total) {
	}

	public record TotalPorDia(LocalDate dia, int vendas, BigDecimal total) {
	}

	public record SkuVendido(String sku, String descricao, int quantidade, BigDecimal total) {
	}
}
