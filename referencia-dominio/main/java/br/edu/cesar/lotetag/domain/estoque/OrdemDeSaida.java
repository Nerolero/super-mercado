package br.edu.cesar.lotetag.domain.estoque;

import java.time.LocalDate;
import java.util.*;

/**
 * Padrão Iterator. Percorre os lotes disponíveis na ordem de saída FEFO: o que vence
 * primeiro sai primeiro; empate pela data de entrega e depois pelo número.
 * Lotes vencidos, bloqueados, em recall ou esgotados ficam fora.
 */
public final class OrdemDeSaida implements Iterable<Lote> {
    private static final Comparator<Lote> FEFO = Comparator.comparing(Lote::getValidade)
            .thenComparing(Lote::getDataEntrega).thenComparing(Lote::getNumero);

    private final List<Lote> lotes;

    public OrdemDeSaida(Collection<Lote> todos, LocalDate hoje) {
        List<Lote> disponiveis = new ArrayList<>();
        for (Lote l : todos) {
            if (l.disponivelParaSaida(hoje)) disponiveis.add(l);
        }
        disponiveis.sort(FEFO);
        this.lotes = List.copyOf(disponiveis);
    }

    @Override
    public Iterator<Lote> iterator() {
        return new IteradorFefo();
    }

    /** Posição na ordem de saída (1º, 2º...) ou vazio se o lote está fora da ordem. */
    public OptionalInt posicao(LoteId id) {
        int i = 1;
        for (Lote l : this) {
            if (l.getId().equals(id)) return OptionalInt.of(i);
            i++;
        }
        return OptionalInt.empty();
    }

    private final class IteradorFefo implements Iterator<Lote> {
        private int atual = 0;

        @Override
        public boolean hasNext() {
            return atual < lotes.size();
        }

        @Override
        public Lote next() {
            if (!hasNext()) throw new NoSuchElementException();
            return lotes.get(atual++);
        }
    }
}
