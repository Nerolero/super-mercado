package br.edu.cesar.lotetag.domain.suprimentos;

import java.math.BigDecimal;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

/** Linha da compra. O produto é referenciado só pelo identificador (outro contexto). */
public record ItemCompra(String produtoId, int quantidadePrevista, BigDecimal custoUnitario) {
    public ItemCompra {
        exigir(preenchido(produtoId), "Informe o produto");
        exigir(quantidadePrevista > 0, "A quantidade deve ser maior que zero");
        exigir(custoUnitario != null && custoUnitario.signum() > 0, "O custo unitário deve ser maior que zero");
    }

    public BigDecimal subtotal() {
        return custoUnitario.multiply(BigDecimal.valueOf(quantidadePrevista));
    }
}
