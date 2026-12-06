package br.edu.cesar.lotetag.domain.estoque;

import java.time.LocalDate;

/** Evento de domínio publicado quando o status do lote muda (bloqueio, recall, descarte...). */
public record StatusDoLoteAlterado(LoteId loteId, ProdutoId produtoId, StatusLote anterior, StatusLote novo,
                                   LocalDate data) {
}
