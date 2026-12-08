package br.edu.cesar.supermercado.aplicacao.rastreabilidade.recall;

import java.time.LocalDateTime;
import java.util.List;

public record RecallResumo(String id, String origem, String sku, String motivo, LocalDateTime abertura, String etapa,
		String destinoFinal, LocalDateTime encerramento, List<Tarefa> tarefas) {

	public record Tarefa(String lote, int quantidadeARecolher, int quantidadeRecolhida, boolean concluida) {
	}
}
