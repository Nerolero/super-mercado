package br.edu.cesar.supermercado.dominio.rastreabilidade.lote;

/** Entrada das unidades que o cliente devolveu com a destinação RETORNAR_AO_ESTOQUE (INV-LOTE-17). */
public final class RetornoDeCliente extends MovimentacaoDeLote {
	public RetornoDeCliente(int quantidade) {
		super(quantidade);
	}

	@Override
	protected void validar(Lote lote) {
		if (getQuantidade() <= 0) {
			throw new IllegalArgumentException("A quantidade devolvida deve ser maior que zero");
		}
	}

	@Override
	protected int novaQuantidade(Lote lote) {
		return lote.getQuantidade() + getQuantidade();
	}
}
