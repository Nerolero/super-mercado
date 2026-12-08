package br.edu.cesar.supermercado.dominio.vendas.venda;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/**
 * Item da venda: SKU, lote (escolhido por FEFO), quantidade e preço final. A descrição do SKU é guardada
 * para o Cupom.
 */
public class ItemVenda {
	private final SkuId sku;
	private final LoteId lote;
	private final String descricao;
	private final int quantidade;
	private final BigDecimal precoFinal;

	public ItemVenda(SkuId sku, LoteId lote, String descricao, int quantidade, BigDecimal precoFinal) {
		notNull(sku, "O SKU não pode ser nulo");
		notNull(lote, "O lote não pode ser nulo");
		notBlank(descricao, "A descrição do SKU não pode ser vazia");
		isTrue(quantidade > 0, "A quantidade deve ser maior que zero");
		notNull(precoFinal, "O preço final não pode ser nulo");
		isTrue(precoFinal.signum() > 0, "O preço final deve ser maior que zero");
		this.sku = sku;
		this.lote = lote;
		this.descricao = descricao;
		this.quantidade = quantidade;
		this.precoFinal = precoFinal.setScale(2, RoundingMode.HALF_EVEN);
	}

	public SkuId getSku() {
		return sku;
	}

	public LoteId getLote() {
		return lote;
	}

	public String getDescricao() {
		return descricao;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public BigDecimal getPrecoFinal() {
		return precoFinal;
	}

	public BigDecimal getSubtotal() {
		return precoFinal.multiply(BigDecimal.valueOf(quantidade)).setScale(2, RoundingMode.HALF_EVEN);
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof ItemVenda outro && sku.equals(outro.sku) && lote.equals(outro.lote)
				&& descricao.equals(outro.descricao) && quantidade == outro.quantidade
				&& precoFinal.equals(outro.precoFinal);
	}

	@Override
	public int hashCode() {
		return Objects.hash(sku, lote, descricao, quantidade, precoFinal);
	}

	@Override
	public String toString() {
		return descricao + " (" + lote + ") x" + quantidade + " a " + precoFinal;
	}
}
