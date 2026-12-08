package br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notNull;

import java.util.Objects;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/** Unidades de um lote que voltam ao CD. */
public class ItemDevolucaoAoCd {
	private final LoteId lote;
	private final SkuId sku;
	private final int quantidade;

	public ItemDevolucaoAoCd(LoteId lote, SkuId sku, int quantidade) {
		notNull(lote, "O lote não pode ser nulo");
		notNull(sku, "O SKU não pode ser nulo");
		isTrue(quantidade > 0, "A quantidade deve ser maior que zero");
		this.lote = lote;
		this.sku = sku;
		this.quantidade = quantidade;
	}

	public LoteId getLote() {
		return lote;
	}

	public SkuId getSku() {
		return sku;
	}

	public int getQuantidade() {
		return quantidade;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof ItemDevolucaoAoCd outro && lote.equals(outro.lote) && sku.equals(outro.sku)
				&& quantidade == outro.quantidade;
	}

	@Override
	public int hashCode() {
		return Objects.hash(lote, sku, quantidade);
	}

	@Override
	public String toString() {
		return lote + " x" + quantidade;
	}
}
