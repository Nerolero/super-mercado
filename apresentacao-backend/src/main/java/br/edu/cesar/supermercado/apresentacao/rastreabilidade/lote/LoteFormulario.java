package br.edu.cesar.supermercado.apresentacao.rastreabilidade.lote;

import java.time.LocalDate;

/** Formulário de cadastro de lote. Sem listas de apoio por enquanto: o SKU é informado pelo id. */
public record LoteFormulario(LoteDto lote) {
	public static class LoteDto {
		public String sku;
		public String numero;
		public LocalDate validade;
		public int quantidade;
	}
}
