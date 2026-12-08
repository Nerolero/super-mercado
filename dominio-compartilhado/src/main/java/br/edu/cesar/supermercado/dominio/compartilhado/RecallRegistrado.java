package br.edu.cesar.supermercado.dominio.compartilhado;

import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notEmpty;
import static org.apache.commons.lang3.Validate.notNull;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Publicado pelo Recall (Tomás) quando o recall é registrado. Rastreabilidade (Lote, Luís) observa e coloca cada
 * lote em EM_QUARENTENA (lote em quarentena não é vendido nem entra em promoção). {@code recall} é o número do
 * comunicado.
 */
public class RecallRegistrado {
	private final String recall;
	private final SkuId sku;
	private final List<LoteId> lotes;
	private final LocalDateTime ocorreuEm;

	public RecallRegistrado(String recall, SkuId sku, List<LoteId> lotes, LocalDateTime ocorreuEm) {
		notBlank(recall, "O número do recall não pode ser vazio");
		notNull(sku, "O SKU não pode ser nulo");
		notEmpty(lotes, "O recall precisa de ao menos um lote");
		notNull(ocorreuEm, "A data não pode ser nula");
		this.recall = recall;
		this.sku = sku;
		this.lotes = List.copyOf(lotes);
		this.ocorreuEm = ocorreuEm;
	}

	public String getRecall() {
		return recall;
	}

	public SkuId getSku() {
		return sku;
	}

	public List<LoteId> getLotes() {
		return lotes;
	}

	public LocalDateTime getOcorreuEm() {
		return ocorreuEm;
	}

	@Override
	public String toString() {
		return "RecallRegistrado[" + recall + ", " + sku + ", " + lotes + "]";
	}
}
