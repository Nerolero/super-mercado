package dev.supermercado.dominio.vendas_pdv.domain.port;

import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.CodigoDeBarras;
import java.math.BigDecimal;

/**
 * Porta de saída (outgoing port) para consultar preço no contexto Catalogo.
 * Implementação fica na infraestrutura. O domínio de Vendas PDV não conhece
 * a classe Sku de outro contexto — recebe apenas CodigoDeBarras (String).
 */
public interface ConsultaPrecoCatalogo {
    BigDecimal consultarPreco(CodigoDeBarras codigo);
}
