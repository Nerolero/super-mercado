package br.edu.cesar.supermercado.dominio.rastreabilidade.lote;

import java.util.Iterator;
import java.util.NoSuchElementException;

// Pattern: Iterator — iterador concreto da OrdemDeSaida; só ele conhece o vetor interno.
class OrdemDeSaidaIterator implements Iterator<Lote> {
	private final Lote[] lotes;
	private int proximo;

	OrdemDeSaidaIterator(Lote[] lotes) {
		this.lotes = lotes;
	}

	@Override
	public boolean hasNext() {
		return proximo < lotes.length;
	}

	@Override
	public Lote next() {
		if (!hasNext()) {
			throw new NoSuchElementException("Não há mais lotes na ordem de saída");
		}
		return lotes[proximo++];
	}
}
