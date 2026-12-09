package br.edu.cesar.supermercado.dominio.rastreabilidade.lote;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/** Unidades de um SKU fabricadas juntas, com número, validade e quantidade (raiz do agregado Lotes). */
public class Lote {
	private final LoteId id;
	private final String numero;
	private final SkuId sku;
	private final LocalDate validade;
	private int quantidade;
	private final List<MovimentacaoDeLote> movimentacoes;

	public Lote(LoteId id, String numero, SkuId sku, LocalDate validade, int quantidade) {
		this(id, numero, sku, validade, quantidade, List.of());
	}

	public Lote(LoteId id, String numero, SkuId sku, LocalDate validade, int quantidade,
			List<MovimentacaoDeLote> movimentacoes) {
		notNull(id, "O id do lote não pode ser nulo");
		notBlank(numero, "O número do lote não pode ser vazio");
		notNull(sku, "O SKU do lote não pode ser nulo");
		notNull(validade, "A validade do lote não pode ser nula");
		isTrue(quantidade >= 0, "A quantidade do lote não pode ser negativa");
		notNull(movimentacoes, "As movimentações do lote não podem ser nulas");
		this.id = id;
		this.numero = numero;
		this.sku = sku;
		this.validade = validade;
		this.quantidade = quantidade;
		this.movimentacoes = new ArrayList<>(movimentacoes);
	}

	/** Controle de Inventário: corrige a quantidade para a quantidade contada (Template Method). */
	public void ajustarQuantidade(int quantidadeContada) {
		new AjusteDeInventario(quantidadeContada).aplicar(this);
	}

	/** Controle de Inventário: baixa unidades perdidas, com motivo; ao chegar a zero o lote fica ESGOTADO. */
	public void baixarPorPerda(int quantidade, MotivoPerda motivo) {
		new BaixaPorPerda(quantidade, motivo).aplicar(this);
	}

	// Último passo de MovimentacaoDeLote.aplicar: só a movimentação já validada muda a quantidade (INV-LOTE-12)
	void alterarQuantidade(MovimentacaoDeLote movimentacao, int novaQuantidade) {
		notNull(movimentacao, "A movimentação não pode ser nula");
		isTrue(novaQuantidade >= 0, "A quantidade do lote não pode ser negativa");
		quantidade = novaQuantidade;
		movimentacoes.add(movimentacao);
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

	public List<MovimentacaoDeLote> getMovimentacoes() {
		return List.copyOf(movimentacoes);
	}

	@Override
	public String toString() {
		return numero;
	}
}
