package br.edu.cesar.supermercado.dominio.rastreabilidade.lote;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;
import static org.apache.commons.lang3.Validate.validState;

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
	// Situação vinda de Recall e Devoluções (D60): EM_QUARENTENA, DEVOLVIDO ou DESCARTADO; null = calculada (INV-LOTE-9)
	private SituacaoLote situacaoRegistrada;

	public Lote(LoteId id, String numero, SkuId sku, LocalDate validade, int quantidade) {
		this(id, numero, sku, validade, quantidade, List.of(), null);
	}

	public Lote(LoteId id, String numero, SkuId sku, LocalDate validade, int quantidade,
			List<MovimentacaoDeLote> movimentacoes, SituacaoLote situacaoRegistrada) {
		notNull(id, "O id do lote não pode ser nulo");
		notBlank(numero, "O número do lote não pode ser vazio");
		notNull(sku, "O SKU do lote não pode ser nulo");
		notNull(validade, "A validade do lote não pode ser nula");
		isTrue(quantidade >= 0, "A quantidade do lote não pode ser negativa");
		notNull(movimentacoes, "As movimentações do lote não podem ser nulas");
		isTrue(situacaoRegistrada == null || situacaoRegistrada == SituacaoLote.EM_QUARENTENA
				|| situacaoRegistrada == SituacaoLote.DEVOLVIDO || situacaoRegistrada == SituacaoLote.DESCARTADO,
				"A situação registrada do lote só pode ser EM_QUARENTENA, DEVOLVIDO ou DESCARTADO");
		this.id = id;
		this.numero = numero;
		this.sku = sku;
		this.validade = validade;
		this.quantidade = quantidade;
		this.movimentacoes = new ArrayList<>(movimentacoes);
		this.situacaoRegistrada = situacaoRegistrada;
	}

	/** Controle de Inventário: corrige a quantidade para a quantidade contada (Template Method). */
	public void ajustarQuantidade(int quantidadeContada) {
		new AjusteDeInventario(quantidadeContada).aplicar(this);
	}

	/** Controle de Inventário: baixa unidades perdidas, com motivo; ao chegar a zero o lote fica ESGOTADO. */
	public void baixarPorPerda(int quantidade, MotivoPerda motivo) {
		new BaixaPorPerda(quantidade, motivo).aplicar(this);
	}

	/** Vendas (SellOutRegistrado): baixa das unidades vendidas no PDV (INV-LOTE-13). */
	public void darBaixa(int quantidade) {
		new BaixaPorVenda(quantidade).aplicar(this);
	}

	/** Recall registrado: o lote sai da venda (INV-LOTE-14). */
	public void colocarEmQuarentena() {
		validState(situacaoRegistrada != SituacaoLote.EM_QUARENTENA, "O lote já está em quarentena");
		situacaoRegistrada = SituacaoLote.EM_QUARENTENA;
	}

	/** O lote em quarentena volta à situação calculada (INV-LOTE-14). */
	public void retirarDaQuarentena() {
		validState(emQuarentena(), "O lote não está em quarentena");
		situacaoRegistrada = null;
	}

	/** Recall encerrado com DESTRUICAO: todas as unidades saem e o lote fica DESCARTADO (INV-LOTE-15). */
	public void descartar() {
		validState(emQuarentena(), "Só lote em quarentena é descartado");
		new Descarte(quantidade).aplicar(this);
		situacaoRegistrada = SituacaoLote.DESCARTADO;
	}

	/** Devolução ao CD enviada: as unidades saem; ao chegar a zero o lote fica DEVOLVIDO (INV-LOTE-16). */
	public void devolverAoCd(int quantidade) {
		new BaixaPorDevolucaoAoCd(quantidade).aplicar(this);
		if (this.quantidade == 0) {
			situacaoRegistrada = SituacaoLote.DEVOLVIDO;
		}
	}

	/** Devolução de cliente com destinação RETORNAR_AO_ESTOQUE: as unidades voltam ao lote (INV-LOTE-17). */
	public void retornarAoEstoque(int quantidade) {
		new RetornoDeCliente(quantidade).aplicar(this);
	}

	private boolean emQuarentena() {
		return situacaoRegistrada == SituacaoLote.EM_QUARENTENA;
	}

	// Último passo de MovimentacaoDeLote.aplicar: só a movimentação já validada muda a quantidade (INV-LOTE-12)
	void alterarQuantidade(MovimentacaoDeLote movimentacao, int novaQuantidade) {
		notNull(movimentacao, "A movimentação não pode ser nula");
		isTrue(novaQuantidade >= 0, "A quantidade do lote não pode ser negativa");
		quantidade = novaQuantidade;
		movimentacoes.add(movimentacao);
	}

	// Situação registrada (D60) vem primeiro; senão INV-LOTE-9: sem quantidade → ESGOTADO; validade já passada →
	// VENCIDO; senão ATIVO (vence ao fim do dia)
	public SituacaoLote situacao(LocalDate hoje) {
		notNull(hoje, "A data de hoje não pode ser nula");
		if (situacaoRegistrada != null) {
			return situacaoRegistrada;
		}
		if (quantidade == 0) {
			return SituacaoLote.ESGOTADO;
		}
		if (validade.isBefore(hoje)) {
			return SituacaoLote.VENCIDO;
		}
		return SituacaoLote.ATIVO;
	}

	/** INV-LOTE-2: só o lote ATIVO é vendido (fora de quarentena, dentro da validade e com unidades). */
	public boolean disponivelParaVenda(LocalDate hoje) {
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

	public SituacaoLote getSituacaoRegistrada() {
		return situacaoRegistrada;
	}

	public List<MovimentacaoDeLote> getMovimentacoes() {
		return List.copyOf(movimentacoes);
	}

	@Override
	public String toString() {
		return numero;
	}
}
