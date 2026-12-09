package br.edu.cesar.supermercado.dominio.rastreabilidade.lote;

import static org.apache.commons.lang3.Validate.notNull;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/**
 * Ordem FEFO de saída dos lotes de um SKU (INV-LOTE-2): só lotes ATIVOS, do que vence primeiro ao que vence
 * por último e, com a mesma validade, do menor número ao maior.
 */
// Pattern: Iterator — o cliente percorre os lotes com for-each sem ver a coleção nem a regra de ordenação.
public class OrdemDeSaida implements Iterable<Lote> {
	private final SkuId sku;
	private final Lote[] lotes;

	public OrdemDeSaida(SkuId sku, List<Lote> lotes, LocalDate hoje) {
		notNull(sku, "O SKU não pode ser nulo");
		notNull(lotes, "Os lotes não podem ser nulos");
		notNull(hoje, "A data de hoje não pode ser nula");
		this.sku = sku;
		this.lotes = lotes.stream()
				.filter(lote -> sku.equals(lote.getSku()) && lote.disponivelParaVenda(hoje))
				.sorted(Comparator.comparing(Lote::getValidade).thenComparing(Lote::getNumero))
				.toArray(Lote[]::new);
	}

	public SkuId getSku() {
		return sku;
	}

	@Override
	public Iterator<Lote> iterator() {
		return new OrdemDeSaidaIterator(lotes);
	}
}
