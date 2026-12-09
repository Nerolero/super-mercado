package br.edu.cesar.supermercado.dominio.compartilhado;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notEmpty;
import static org.apache.commons.lang3.Validate.notNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Sell-out: fato "venda finalizada" (docs/dominio.md §4.3). Publicado por Vendas (Tomás) ao fechar a venda.
 * Observado por Rastreabilidade (baixa nos lotes), Motor EDR e Reposição (giro).
 * Cada item diz de qual lote saíram as unidades de qual SKU.
 */
public class SellOutRegistrado {
	private final VendaId venda;
	private final List<Item> itens;
	private final LocalDateTime ocorreuEm;

	public SellOutRegistrado(VendaId venda, List<Item> itens, LocalDateTime ocorreuEm) {
		notNull(venda, "A venda não pode ser nula");
		notEmpty(itens, "O sell-out precisa de ao menos um item");
		notNull(ocorreuEm, "A data do sell-out não pode ser nula");
		this.venda = venda;
		this.itens = List.copyOf(itens);
		this.ocorreuEm = ocorreuEm;
	}

	public VendaId getVenda() {
		return venda;
	}

	public List<Item> getItens() {
		return itens;
	}

	public LocalDateTime getOcorreuEm() {
		return ocorreuEm;
	}

	@Override
	public String toString() {
		return "SellOutRegistrado[" + venda + ", " + itens + ", " + ocorreuEm + "]";
	}

	/** Unidades de um SKU que saíram de um lote. */
	public static class Item {
		private final SkuId sku;
		private final LoteId lote;
		private final int quantidade;

		public Item(SkuId sku, LoteId lote, int quantidade) {
			notNull(sku, "O SKU não pode ser nulo");
			notNull(lote, "O lote não pode ser nulo");
			isTrue(quantidade > 0, "A quantidade deve ser maior que zero");
			this.sku = sku;
			this.lote = lote;
			this.quantidade = quantidade;
		}

		public SkuId getSku() {
			return sku;
		}

		public LoteId getLote() {
			return lote;
		}

		public int getQuantidade() {
			return quantidade;
		}

		@Override
		public boolean equals(Object obj) {
			return obj instanceof Item outro && sku.equals(outro.sku) && lote.equals(outro.lote)
					&& quantidade == outro.quantidade;
		}

		@Override
		public int hashCode() {
			return Objects.hash(sku, lote, quantidade);
		}

		@Override
		public String toString() {
			return sku + "/" + lote + " x" + quantidade;
		}
	}
}
