package br.edu.cesar.supermercado.dominio.compartilhado;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notEmpty;
import static org.apache.commons.lang3.Validate.notNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Publicado por Devoluções (Tomás) quando a Devolução ao CD (B2B) é enviada com a Guia de Devolução.
 * Observado por Rastreabilidade (Luís), que tira as unidades de cada lote e marca o lote como DEVOLVIDO
 * (docs/dominio.md P2c).
 */
public class DevolucaoAoCdEnviada {
	private final String guia;
	private final List<Item> itens;
	private final LocalDateTime ocorreuEm;

	public DevolucaoAoCdEnviada(String guia, List<Item> itens, LocalDateTime ocorreuEm) {
		notBlank(guia, "O número da guia não pode ser vazio");
		notEmpty(itens, "A devolução ao CD precisa de ao menos um item");
		notNull(ocorreuEm, "A data não pode ser nula");
		this.guia = guia;
		this.itens = List.copyOf(itens);
		this.ocorreuEm = ocorreuEm;
	}

	/** Número da Guia de Devolução. */
	public String getGuia() {
		return guia;
	}

	public List<Item> getItens() {
		return itens;
	}

	public LocalDateTime getOcorreuEm() {
		return ocorreuEm;
	}

	@Override
	public String toString() {
		return "DevolucaoAoCdEnviada[" + guia + ", " + itens + "]";
	}

	/** Unidades de um lote devolvidas ao CD. */
	public static class Item {
		private final LoteId lote;
		private final int quantidade;

		public Item(LoteId lote, int quantidade) {
			notNull(lote, "O lote não pode ser nulo");
			isTrue(quantidade > 0, "A quantidade deve ser maior que zero");
			this.lote = lote;
			this.quantidade = quantidade;
		}

		public LoteId getLote() {
			return lote;
		}

		public int getQuantidade() {
			return quantidade;
		}

		@Override
		public boolean equals(Object obj) {
			return obj instanceof Item outro && lote.equals(outro.lote) && quantidade == outro.quantidade;
		}

		@Override
		public int hashCode() {
			return Objects.hash(lote, quantidade);
		}

		@Override
		public String toString() {
			return lote + " x" + quantidade;
		}
	}
}
