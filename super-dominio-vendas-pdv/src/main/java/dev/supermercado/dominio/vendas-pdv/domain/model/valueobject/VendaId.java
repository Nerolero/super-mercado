package dev.supermercado.dominio.vendas_pdv.domain.model.valueobject;

import dev.supermercado.comum.domain.valueobject.Identificador;

/**
 * Identificador de uma Venda (PDV). Dono do contexto: Tomás.
 * Referências a outros contextos (SkuId, LoteId) são feitas apenas por String.
 */
public record VendaId(String valor) implements Identificador {
    public VendaId {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("VendaId não pode ser vazio");
        }
    }
}
