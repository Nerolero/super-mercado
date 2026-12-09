package br.edu.cesar.supermercado.dominio.rastreabilidade.lote;

/** Saída das unidades vendidas no PDV (SellOutRegistrado, INV-LOTE-13). */
public final class BaixaPorVenda extends MovimentacaoDeLote {
	public BaixaPorVenda(int quantidade) {
		super(quantidade);
	}

	@Override
	protected void validar(Lote lote) {
		validarSaida(lote);
	}

	@Override
	protected int novaQuantidade(Lote lote) {
		return lote.getQuantidade() - getQuantidade();
	}
}
