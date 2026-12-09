package br.edu.cesar.supermercado.dominio.motoredr.regra;

/**
 * Sugere ao gerente criar uma promoção para o lote (ou o SKU). A promoção não é criada sozinha: o desconto passa
 * pelo teto da cooperativa e é o gerente quem decide (tela Promoções).
 */
// Pattern: Strategy — estratégia concreta
public class SugerirPromocao extends ConsequenciaComNotificacao {
	public SugerirPromocao(NotificacaoRepositorio notificacoes) {
		super(notificacoes);
	}

	@Override
	public TipoConsequencia getTipo() {
		return TipoConsequencia.SUGERIR_PROMOCAO;
	}

	@Override
	protected TipoNotificacao tipoDaNotificacao() {
		return TipoNotificacao.SUGESTAO_DE_PROMOCAO;
	}

	@Override
	public String descrever(RegraEdr regra, Fato fato) {
		return "Sugestão: criar promoção para " + sobre(fato) + " (regra '" + regra.getNome() + "')";
	}
}
