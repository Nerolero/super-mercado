package dev.supermercado.dominio.vendas_pdv.domain.model.valueobject;

import dev.supermercado.comum.domain.valueobject.Identificador;

/**
 * Forma de pagamento registrada no fechamento da venda.
 * Sem integração real com maquininha ou banco.
 */
public enum FormaPagamento implements Identificador {
    DINHEIRO("Dinheiro"),
    CARTAO_DE_DEBITO("Cartão de débito"),
    CARTAO_DE_CREDITO("Cartão de crédito"),
    PIX("Pix");

    private final String descricao;

    FormaPagamento(String descricao) {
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
