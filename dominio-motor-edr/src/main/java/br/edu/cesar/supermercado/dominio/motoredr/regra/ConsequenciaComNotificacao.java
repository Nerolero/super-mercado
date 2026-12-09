package br.edu.cesar.supermercado.dominio.motoredr.regra;

import static org.apache.commons.lang3.Validate.notNull;

import java.time.LocalDateTime;
import java.util.UUID;

/** Base das três estratégias: todas avisam o gerente; cada uma decide o tipo e o texto do aviso. */
abstract class ConsequenciaComNotificacao implements Consequencia {
	private final NotificacaoRepositorio notificacoes;

	ConsequenciaComNotificacao(NotificacaoRepositorio notificacoes) {
		notNull(notificacoes, "O repositório de notificações não pode ser nulo");
		this.notificacoes = notificacoes;
	}

	protected abstract TipoNotificacao tipoDaNotificacao();

	@Override
	public void executar(RegraEdr regra, Fato fato, LocalDateTime agora) {
		notificacoes.salvar(new Notificacao(UUID.randomUUID().toString(), tipoDaNotificacao(), descrever(regra, fato),
				regra.getId(), fato.getSku(), fato.getLote(), agora));
	}

	protected static String sobre(Fato fato) {
		return fato.getLote() == null ? "o SKU " + fato.getSku().getValor()
				: "o lote " + fato.getLote().getValor() + " do SKU " + fato.getSku().getValor();
	}
}
