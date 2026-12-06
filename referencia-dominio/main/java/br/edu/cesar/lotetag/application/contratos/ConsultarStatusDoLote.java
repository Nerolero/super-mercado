package br.edu.cesar.lotetag.application.contratos;

import br.edu.cesar.lotetag.domain.estoque.StatusLote;

/** Contrato Estoque → Comercial: lote vencido, bloqueado, em recall ou esgotado fica fora das promoções. */
public interface ConsultarStatusDoLote {
    StatusLote status(String loteId);

    boolean impedido(String loteId);
}
