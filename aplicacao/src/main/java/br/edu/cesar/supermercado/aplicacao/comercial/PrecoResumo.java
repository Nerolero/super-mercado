package br.edu.cesar.supermercado.aplicacao.comercial;

import java.math.BigDecimal;

/** Preço final e como ele foi formado (camadas do Decorator). */
public record PrecoResumo(BigDecimal valor, String descricao) {
}
