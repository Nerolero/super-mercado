package br.edu.cesar.supermercado.dominio.rastreabilidade.lote;

import static org.apache.commons.lang3.Validate.notNull;

/**
 * Movimentação de um lote: ajuste e baixa por perda (Controle de Inventário) e as reações a Vendas, Recall e
 * Devoluções (venda, devolução ao CD, retorno de cliente e descarte).
 *
 * Pattern: Template Method — {@link #aplicar(Lote)} fixa o esqueleto (valida, muda a quantidade e se registra no
 * lote); as subclasses só definem os passos que variam: {@link #validar(Lote)} e {@link #novaQuantidade(Lote)}.
 */
public abstract sealed class MovimentacaoDeLote permits AjusteDeInventario, BaixaPorPerda, BaixaPorVenda, BaixaPorDevolucaoAoCd,
		RetornoDeCliente, Descarte {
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

	// Passo comum às saídas de unidades (perda, venda, devolução ao CD): INV-LOTE-10 e INV-LOTE-5
	protected final void validarSaida(Lote lote) {
		if (quantidade <= 0) {
			throw new IllegalArgumentException("A quantidade da baixa deve ser maior que zero");
		}
		if (quantidade > lote.getQuantidade()) {
			throw new IllegalStateException("A quantidade da baixa não pode ser maior que a quantidade do lote");
		}
	}

	protected abstract int novaQuantidade(Lote lote);

	public int getQuantidade() {
		return quantidade;
	}
}
