package dev.supermercado.dominio.vendas_pdv.infrastructure.persistence.memoria;

import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.CodigoDeBarras;
import dev.supermercado.dominio.vendas_pdv.domain.port.ConsultaPrecoCatalogo;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Implementação em memória da porta ConsultaPrecoCatalogo.
 * Retorna preço fixo por código de barras. Útil para testes e desenvolvimento
 * enquanto o contexto Catalogo não está pronto.
 */
public class ConsultaPrecoCatalogoEmMemoria implements ConsultaPrecoCatalogo {

    private final Map<String, BigDecimal> precos = new HashMap<>();

    public ConsultaPrecoCatalogoEmMemoria() {
        // Preços de exemplo para desenvolvimento
        precos.put("7891000100103", new BigDecimal("5.49")); // Leite Integral 1L
        precos.put("7891000100110", new BigDecimal("6.90")); // Iogurte Morango 170g
        precos.put("7891000100127", new BigDecimal("24.90")); // Queijo Mussarela 500g
        precos.put("7891000100134", new BigDecimal("27.90")); // Queijo Prato 500g
    }

    @Override
    public BigDecimal consultarPreco(CodigoDeBarras codigo) {
        return precos.getOrDefault(codigo.valor(), BigDecimal.ZERO);
    }

    public void definirPreco(String codigo, BigDecimal preco) {
        precos.put(codigo, preco);
    }
}
