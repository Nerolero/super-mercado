package br.edu.cesar.supermercado.dominio.rastreabilidade.lote;

import static org.apache.commons.lang3.Validate.notNull;

/** Saída de unidades do lote por perda, com motivo obrigatório (INV-LOTE-4, 5 e 10). */
public final class BaixaPorPerda extends MovimentacaoDeLote {
	private final MotivoPerda motivo;

	public BaixaPorPerda(int quantidade, MotivoPerda motivo) {
		super(quantidade);
		this.motivo = motivo;
	}

	@Override
	protected void validar(Lote lote) {
		notNull(motivo, "O motivo da baixa por perda é obrigatório");
		if (getQuantidade() <= 0) {
			throw new IllegalArgumentException("A quantidade da baixa deve ser maior que zero");
		}
		if (getQuantidade() > lote.getQuantidade()) {
			throw new IllegalStateException("A quantidade da baixa não pode ser maior que a quantidade do lote");
		}
	}

	@Override
	protected int novaQuantidade(Lote lote) {
		return lote.getQuantidade() - getQuantidade();
	}

	public MotivoPerda getMotivo() {
		return motivo;
	}
}
