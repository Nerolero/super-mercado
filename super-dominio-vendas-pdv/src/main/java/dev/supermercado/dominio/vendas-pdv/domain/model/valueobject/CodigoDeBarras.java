package dev.supermercado.dominio.vendas_pdv.domain.model.valueobject;

import dev.supermercado.comum.domain.valueobject.Identificador;

/**
 * Código de barras de um SKU. Usado apenas para consulta no PDV.
 * Não depende da entidade Sku de outro contexto.
 */
public record CodigoDeBarras(String valor) implements Identificador {
    public CodigoDeBarras {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Código de barras não pode ser vazio");
        }
    }
}
