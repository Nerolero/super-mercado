package br.edu.cesar.lotetag.domain.estoque;

import java.time.LocalDate;
import java.util.Collection;

/** Serviço de domínio: estoque disponível = soma dos lotes ativos e perto do vencimento. */
public final class CalculoDeEstoque {
    private CalculoDeEstoque() {
    }

    public static int estoqueDisponivel(Collection<Lote> lotesDoProduto, LocalDate hoje) {
        return lotesDoProduto.stream().filter(l -> l.disponivelParaSaida(hoje)).mapToInt(Lote::getQuantidade).sum();
    }
}
