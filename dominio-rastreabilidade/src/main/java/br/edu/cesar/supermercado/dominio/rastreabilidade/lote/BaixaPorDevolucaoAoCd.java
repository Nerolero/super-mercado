package br.edu.cesar.supermercado.dominio.rastreabilidade.lote;

/** Saída das unidades enviadas ao CD (DevolucaoAoCdEnviada, INV-LOTE-16). */
public final class BaixaPorDevolucaoAoCd extends MovimentacaoDeLote {
	public BaixaPorDevolucaoAoCd(int quantidade) {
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
