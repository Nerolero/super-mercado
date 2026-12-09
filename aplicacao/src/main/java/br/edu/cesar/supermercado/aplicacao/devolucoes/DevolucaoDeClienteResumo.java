package br.edu.cesar.supermercado.aplicacao.devolucoes;

import java.time.LocalDateTime;

public record DevolucaoDeClienteResumo(String id, String venda, String sku, String lote, int quantidade,
		String motivo, LocalDateTime registradaEm, String destinacao, LocalDateTime destinadaEm) {
}
