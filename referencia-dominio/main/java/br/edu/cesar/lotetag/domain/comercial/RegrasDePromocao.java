package br.edu.cesar.lotetag.domain.comercial;

import java.util.Collection;

import static br.edu.cesar.lotetag.domain.comum.Regras.exigir;

/** Serviço de domínio: regras que envolvem outras promoções e o status do lote (outro contexto). */
public final class RegrasDePromocao {
    private RegrasDePromocao() {
    }

    /**
     * @param loteImpedido  para alvo Lote: o lote está vencido, bloqueado, em recall ou esgotado
     * @param doMesmoAlvo   promoções já existentes para o mesmo alvo
     */
    public static void validarNova(Promocao nova, boolean loteImpedido, Collection<Promocao> doMesmoAlvo) {
        if (nova.getAlvo().tipo() != TipoAlvo.LOTE) return;
        exigir(!loteImpedido, "Lote vencido, bloqueado ou em recall não recebe promoção");
        boolean outraNoMesmoLote = doMesmoAlvo.stream()
                .anyMatch(p -> !p.getId().equals(nova.getId()) && p.concorreCom(nova.getVigencia()));
        exigir(!outraNoMesmoLote, "Já existe uma promoção ativa para este lote");
    }
}
