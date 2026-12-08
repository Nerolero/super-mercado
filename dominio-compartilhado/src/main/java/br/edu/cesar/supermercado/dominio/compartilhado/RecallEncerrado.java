package br.edu.cesar.supermercado.dominio.compartilhado;

import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notEmpty;
import static org.apache.commons.lang3.Validate.notNull;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Publicado pelo Recall (Tomás) quando o recall é encerrado. Rastreabilidade (Lote, Luís) observa: com
 * {@link DestinoFinal#DESTRUICAO} os lotes ficam DESCARTADO; com {@link DestinoFinal#DEVOLUCAO_AO_CD} continuam
 * em quarentena até a Devolução ao CD ser enviada ({@link DevolucaoAoCdEnviada}). {@code recall} é o número do
 * comunicado.
 */
public class RecallEncerrado {
	private final String recall;
	private final List<LoteId> lotes;
	private final DestinoFinal destinoFinal;
	private final LocalDateTime ocorreuEm;

	public RecallEncerrado(String recall, List<LoteId> lotes, DestinoFinal destinoFinal, LocalDateTime ocorreuEm) {
		notBlank(recall, "O número do recall não pode ser vazio");
		notEmpty(lotes, "O recall precisa de ao menos um lote");
		notNull(destinoFinal, "O destino final não pode ser nulo");
		notNull(ocorreuEm, "A data não pode ser nula");
		this.recall = recall;
		this.lotes = List.copyOf(lotes);
		this.destinoFinal = destinoFinal;
		this.ocorreuEm = ocorreuEm;
	}

	public String getRecall() {
		return recall;
	}

	public List<LoteId> getLotes() {
		return lotes;
	}

	public DestinoFinal getDestinoFinal() {
		return destinoFinal;
	}

	public LocalDateTime getOcorreuEm() {
		return ocorreuEm;
	}

	@Override
	public String toString() {
		return "RecallEncerrado[" + recall + ", " + lotes + ", " + destinoFinal + "]";
	}
}
