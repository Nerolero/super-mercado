package br.edu.cesar.supermercado.dominio.rastreabilidade.lote;

import static org.apache.commons.lang3.Validate.notNull;

/**
 * Movimentação de inventário de um lote (Controle de Inventário).
 *
 * Pattern: Template Method — {@link #aplicar(Lote)} fixa o esqueleto (valida, muda a quantidade e se registra no
 * lote); as subclasses só definem os passos que variam: {@link #validar(Lote)} e {@link #novaQuantidade(Lote)}.
 */
public abstract sealed class MovimentacaoDeLote permits AjusteDeInventario, BaixaPorPerda {
	private final int quantidade;

	protected MovimentacaoDeLote(int quantidade) {
		this.quantidade = quantidade;
	}

	// Pattern: Template Method — método-modelo final: os passos e a ordem não mudam nas subclasses
	public final void aplicar(Lote lote) {
		notNull(lote, "O lote não pode ser nulo");
		validar(lote);
		lote.alterarQuantidade(this, novaQuantidade(lote));
	}

	protected abstract void validar(Lote lote);

	protected abstract int novaQuantidade(Lote lote);

	public int getQuantidade() {
		return quantidade;
	}
}
