package br.edu.cesar.supermercado.aplicacao.devolucoes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record DevolucaoAoCdResumo(String id, String motivo, LocalDateTime abertura, String situacao, String guia,
		LocalDate dataDaGuia, LocalDateTime conclusao, int quantidadeTotal, List<Item> itens) {

	public record Item(String lote, String sku, int quantidade) {
	}
}
