package br.edu.cesar.supermercado.aplicacao.vendas;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Venda para tela e relatórios; o cupom é a própria venda concluída (cupomEmitidoEm preenchido). */
public record VendaResumo(String id, String operador, LocalDateTime abertura, String situacao,
		String formaPagamento, BigDecimal total, LocalDateTime cupomEmitidoEm, List<ItemVendaResumo> itens) {
}
