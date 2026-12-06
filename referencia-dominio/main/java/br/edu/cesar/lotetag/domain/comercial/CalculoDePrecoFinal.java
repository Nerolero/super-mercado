package br.edu.cesar.lotetag.domain.comercial;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

/**
 * Serviço de domínio que monta a cadeia de decoradores. Descontos se acumulam em sequência:
 * lote → produto → categoria (regra proposta). Lote impedido (vencido, bloqueado, em recall)
 * fica fora de qualquer promoção. O arredondamento para centavos acontece só no fim.
 */
public final class CalculoDePrecoFinal {
    private static final List<TipoAlvo> ORDEM = List.of(TipoAlvo.LOTE, TipoAlvo.PRODUTO, TipoAlvo.CATEGORIA);

    private CalculoDePrecoFinal() {
    }

    public static Preco montar(BigDecimal precoBase, String loteId, String produtoId, String categoriaId,
                               boolean loteImpedido, Collection<Promocao> promocoes, LocalDate dia) {
        Preco preco = new PrecoBase(precoBase);
        if (loteImpedido) return preco;
        for (TipoAlvo tipo : ORDEM) {
            for (Promocao p : promocoes) {
                if (p.getAlvo().tipo() == tipo && p.valeEm(dia) && p.getAlvo().atinge(loteId, produtoId, categoriaId)) {
                    preco = new DescontoPromocional(preco, p);
                }
            }
        }
        return preco;
    }

    public static BigDecimal precoFinal(BigDecimal precoBase, String loteId, String produtoId, String categoriaId,
                                        boolean loteImpedido, Collection<Promocao> promocoes, LocalDate dia) {
        return montar(precoBase, loteId, produtoId, categoriaId, loteImpedido, promocoes, dia).valor()
                .setScale(2, RoundingMode.HALF_UP);
    }
}
