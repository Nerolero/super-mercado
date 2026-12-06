package br.edu.cesar.lotetag.domain.comercial;

import java.math.BigDecimal;

/** Padrão Decorator: decorador concreto. Aplica o desconto de uma promoção sobre o preço que envolve. */
public final class DescontoPromocional implements Preco {
    private static final BigDecimal CEM = BigDecimal.valueOf(100);

    private final Preco envolvido;
    private final Promocao promocao;

    public DescontoPromocional(Preco envolvido, Promocao promocao) {
        this.envolvido = envolvido;
        this.promocao = promocao;
    }

    @Override
    public BigDecimal valor() {
        BigDecimal fator = CEM.subtract(BigDecimal.valueOf(promocao.getPercentual())).divide(CEM);
        return envolvido.valor().multiply(fator);
    }

    @Override
    public String composicao() {
        return envolvido.composicao() + " − " + promocao.getPercentual() + "% ("
                + promocao.getAlvo().tipo().getDescricao().toLowerCase() + ")";
    }
}
