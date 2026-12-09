package br.edu.cesar.supermercado.dominio.rastreabilidade.lote;

/** Correção da quantidade do lote para a quantidade contada (INV-LOTE-11). */
public final class AjusteDeInventario extends MovimentacaoDeLote {
	public AjusteDeInventario(int quantidadeContada) {
		super(quantidadeContada);
	}

	@Override
	protected void validar(Lote lote) {
		if (getQuantidade() < 0) {
			throw new IllegalArgumentException("A quantidade contada não pode ser negativa");
		}
	}

	@Override
	protected int novaQuantidade(Lote lote) {
		return getQuantidade();
	}
}
