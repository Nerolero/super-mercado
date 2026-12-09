package br.edu.cesar.supermercado.apresentacao.rastreabilidade.lote;

import java.time.LocalDate;
import java.util.List;

import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.MotivoPerda;

/** Formulário de cadastro de lote. Sem listas de apoio por enquanto: o SKU é informado pelo id. */
public record LoteFormulario(LoteDto lote) {
	public static class LoteDto {
		public String sku;
		public String numero;
		public LocalDate validade;
		public int quantidade;
	}

	/** Controle de Inventário: quantidade contada do lote. */
	public static class AjusteDeInventarioDto {
		public int quantidade;
	}

	/** Controle de Inventário: baixa por perda; os motivos vêm do enum do domínio. */
	public record BaixaPorPerdaFormulario(BaixaPorPerdaDto baixa, List<MotivoPerda> motivos) {
	}

	public static class BaixaPorPerdaDto {
		public int quantidade;
		public MotivoPerda motivo;
	}
}
