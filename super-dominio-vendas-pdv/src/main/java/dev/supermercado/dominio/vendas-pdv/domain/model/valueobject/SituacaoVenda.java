package dev.supermercado.dominio.vendas_pdv.domain.model.valueobject;

import dev.supermercado.comum.domain.valueobject.Identificador;

/**
 * Situação de uma venda no PDV. Só avança: ABERTA → CONCLUIDA ou ABERTA → CANCELADA.
 */
public enum SituacaoVenda implements Identificador {
    ABERTA("Aberta"),
    CONCLUIDA("Concluída"),
    CANCELADA("Cancelada");

    private final String descricao;

    SituacaoVenda(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String valor() {
        return name();
    }

    public String getDescricao() {
        return descricao;
    }
}
