package br.edu.cesar.lotetag.domain.comercial;

import java.math.BigDecimal;

/** Padrão Decorator: componente. Um preço pode ser o preço base ou um preço "decorado" por um desconto. */
public interface Preco {
    BigDecimal valor();

    String composicao();
}
