package br.edu.cesar.supermercado.aplicacao.rastreabilidade.recall;

import java.time.LocalDate;

public record LoteDoSkuResumo(String lote, String numero, LocalDate validade, int quantidade) {
}
