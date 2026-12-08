package br.edu.cesar.supermercado.aplicacao.relatorios;

import java.time.LocalDate;
import java.util.List;

public record RelatorioDeDevolucoes(LocalDate inicio, LocalDate fim, int devolucoes, int unidades,
		List<Contagem> porMotivo, List<Contagem> porDestinacao, int devolucoesAoCdAbertas, int devolucoesAoCdEnviadas,
		int devolucoesAoCdConcluidas, List<RecallAberto> recallsAbertos) {

	public record Contagem(String chave, int devolucoes, int unidades) {
	}

	public record RecallAberto(String recall, String sku, String etapa, int aRecolher, int recolhida) {
	}
}
