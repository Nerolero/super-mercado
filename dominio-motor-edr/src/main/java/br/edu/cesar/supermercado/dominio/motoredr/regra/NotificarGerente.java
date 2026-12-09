package br.edu.cesar.supermercado.dominio.motoredr.regra;

/** Avisa o gerente do que aconteceu. */
// Pattern: Strategy — estratégia concreta
public class NotificarGerente extends ConsequenciaComNotificacao {
	public NotificarGerente(NotificacaoRepositorio notificacoes) {
		super(notificacoes);
	}

	@Override
	public TipoConsequencia getTipo() {
		return TipoConsequencia.NOTIFICAR_GERENTE;
	}

	@Override
	protected TipoNotificacao tipoDaNotificacao() {
		return TipoNotificacao.AVISO;
	}

	@Override
	public String descrever(RegraEdr regra, Fato fato) {
		return "Regra '" + regra.getNome() + "': " + fato.descrever();
	}
}
