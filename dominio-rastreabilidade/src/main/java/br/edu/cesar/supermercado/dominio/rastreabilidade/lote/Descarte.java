package br.edu.cesar.supermercado.dominio.rastreabilidade.lote;

/** Destruição de todas as unidades do lote em quarentena (recall encerrado com DESTRUICAO, INV-LOTE-15). */
public final class Descarte extends MovimentacaoDeLote {
	public Descarte(int quantidade) {
		super(quantidade);
	}

	@Override
	protected void validar(Lote lote) {
		// Nada a validar: o Lote só descarta em quarentena e informa todas as suas unidades
	}

	@Override
	protected int novaQuantidade(Lote lote) {
		return 0;
	}
}
