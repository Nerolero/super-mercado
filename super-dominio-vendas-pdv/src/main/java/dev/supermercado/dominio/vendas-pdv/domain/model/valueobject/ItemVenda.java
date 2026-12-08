package dev.supermercado.dominio.vendas_pdv.domain.model.valueobject;

import dev.supermercado.comum.domain.valueobject.Identificador;
import java.math.BigDecimal;

/**
 * Item de uma venda: SKU vendido, lote de onde saiu, quantidade e preço cobrado.
 * skuId e loteId são apenas Strings (referências a outros contextos, sem acoplamento).
 */
public record ItemVenda(
        String skuId,
        String loteId,
        int quantidade,
        BigDecimal precoCobrado
) implements Identificador {

    public ItemVenda {
        if (skuId == null || skuId.isBlank()) {
            throw new IllegalArgumentException("skuId é obrigatório");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero");
        }
        if (precoCobrado == null || precoCobrado.signum() <= 0) {
            throw new IllegalArgumentException("Preço cobrado deve ser maior que zero");
        }
    }

    @Override
    public String valor() {
        return skuId + ":" + loteId;
    }

    public BigDecimal subtotal() {
        return precoCobrado.multiply(BigDecimal.valueOf(quantidade));
    }
}
