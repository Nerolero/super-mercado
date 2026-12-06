package br.edu.cesar.lotetag.domain.comercial;

import java.math.BigDecimal;

import static br.edu.cesar.lotetag.domain.comum.Regras.exigir;

/** Padrão Decorator: componente concreto (o preço de venda do produto). */
public record PrecoBase(BigDecimal valor) implements Preco {
    public PrecoBase {
        exigir(valor != null && valor.signum() > 0, "O preço deve ser maior que zero");
    }

    @Override
    public String composicao() {
        return "R$ " + valor.setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
