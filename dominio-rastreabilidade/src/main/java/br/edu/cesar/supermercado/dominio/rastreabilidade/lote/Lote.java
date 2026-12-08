package br.edu.cesar.supermercado.dominio.rastreabilidade.lote;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

import java.time.LocalDate;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/** Unidades de um SKU fabricadas juntas, com número, validade e quantidade (raiz do agregado Lotes). */
public class Lote {
	private final LoteId id;
	private final String numero;
	private final SkuId sku;
	private final LocalDate validade;
	private int quantidade;

	public Lote(LoteId id, String numero, SkuId sku, LocalDate validade, int quantidade) {
		notNull(id, "O id do lote não pode ser nulo");
		notBlank(numero, "O número do lote não pode ser vazio");
		notNull(sku, "O SKU do lote não pode ser nulo");
		notNull(validade, "A validade do lote não pode ser nula");
		isTrue(quantidade >= 0, "A quantidade do lote não pode ser negativa");
		this.id = id;
		this.numero = numero;
		this.sku = sku;
		this.validade = validade;
		this.quantidade = quantidade;
	}

	// INV-LOTE-9: sem quantidade → ESGOTADO; validade já passada → VENCIDO; senão ATIVO (vence ao fim do dia)
	public SituacaoLote situacao(LocalDate hoje) {
		notNull(hoje, "A data de hoje não pode ser nula");
		if (quantidade == 0) {
			return SituacaoLote.ESGOTADO;
		}
		if (validade.isBefore(hoje)) {
			return SituacaoLote.VENCIDO;
		}
		return SituacaoLote.ATIVO;
	}

	public boolean ativo(LocalDate hoje) {
		return situacao(hoje) == SituacaoLote.ATIVO;
	}

	public LoteId getId() {
		return id;
	}

	public String getNumero() {
		return numero;
	}

	public SkuId getSku() {
		return sku;
	}

	public LocalDate getValidade() {
		return validade;
	}

	public int getQuantidade() {
		return quantidade;
	}

	@Override
	public String toString() {
		return numero;
	}
}
