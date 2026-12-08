package br.edu.cesar.supermercado.dominio.rastreabilidade.recall;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notEmpty;
import static org.apache.commons.lang3.Validate.notNull;
import static org.apache.commons.lang3.Validate.validState;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.compartilhado.DestinoFinal;
import br.edu.cesar.supermercado.dominio.compartilhado.RecallRegistrado;
import br.edu.cesar.supermercado.dominio.compartilhado.RecallEncerrado;

/**
 * Recall (raiz do agregado): caso aberto por ordem da ANVISA ou do fabricante que coloca lotes em quarentena e
 * termina com um destino final.
 * INV-RECALL-1 Encerrar recall exige todas as tarefas de recolhimento concluídas e o destino final
 * (docs/dominio.md §4.2 regra 6).
 * INV-RECALL-3 Recall encerrado não muda.
 */
public class Recall {
	private final RecallId id;
	private final OrigemRecall origem;
	private final SkuId sku;
	private final String motivo;
	private final LocalDateTime abertura;
	private EtapaRecall etapa;
	private final List<TarefaDeRecolhimento> tarefas;
	private DestinoFinal destinoFinal;
	private LocalDateTime encerramento;

	/** Registra um recall novo: os lotes entram em quarentena e cada um ganha uma tarefa de recolhimento. */
	public Recall(RecallId id, OrigemRecall origem, SkuId sku, String motivo, LocalDateTime abertura,
			List<TarefaDeRecolhimento> tarefas) {
		this(id, origem, sku, motivo, abertura, EtapaRecall.EM_QUARENTENA, tarefas, null, null);
	}

	/** Reconstrói um recall já existente (repositório). */
	public Recall(RecallId id, OrigemRecall origem, SkuId sku, String motivo, LocalDateTime abertura,
			EtapaRecall etapa, List<TarefaDeRecolhimento> tarefas, DestinoFinal destinoFinal,
			LocalDateTime encerramento) {
		notNull(id, "O número do recall não pode ser nulo");
		notNull(origem, "Informe a origem do recall");
		notNull(sku, "Informe o SKU do recall");
		notBlank(motivo, "Informe o motivo do recall");
		notNull(abertura, "A data do recall não pode ser nula");
		notNull(etapa, "A etapa do recall não pode ser nula");
		notEmpty(tarefas, "Escolha ao menos um lote do SKU");
		isTrue(tarefas.stream().map(TarefaDeRecolhimento::getLote).distinct().count() == tarefas.size(),
				"O mesmo lote foi escolhido mais de uma vez");
		if (etapa == EtapaRecall.ENCERRADO) {
			isTrue(destinoFinal != null && encerramento != null, "Recall encerrado precisa de destino final e data");
		}
		this.id = id;
		this.origem = origem;
		this.sku = sku;
		this.motivo = motivo.trim();
		this.abertura = abertura;
		this.etapa = etapa;
		this.tarefas = new ArrayList<>(tarefas);
		this.destinoFinal = destinoFinal;
		this.encerramento = encerramento;
	}

	public RecallRegistrado registrado() {
		return new RecallRegistrado(id.getValor(), sku, getLotes(), abertura);
	}

	public void registrarRecolhimento(LoteId lote, int quantidade) {
		exigirNaoEncerrado();
		notNull(lote, "Informe o lote recolhido");
		var tarefa = tarefas.stream().filter(t -> t.getLote().equals(lote)).findFirst()
				.orElseThrow(() -> new IllegalArgumentException("O lote " + lote + " não está no recall"));
		tarefa.registrarRecolhimento(quantidade);
		etapa = EtapaRecall.RECOLHENDO;
	}

	public void definirDestino(DestinoFinal destino) {
		exigirNaoEncerrado();
		notNull(destino, "Escolha o destino final");
		destinoFinal = destino;
	}

	public RecallEncerrado encerrar(LocalDateTime agora) {
		exigirNaoEncerrado();
		notNull(agora, "A data de encerramento não pode ser nula");
		validState(tudoRecolhido() && destinoFinal != null,
				"Para encerrar, recolha todas as unidades e escolha o destino final");
		etapa = EtapaRecall.ENCERRADO;
		encerramento = agora;
		return new RecallEncerrado(id.getValor(), getLotes(), destinoFinal, agora);
	}

	public boolean tudoRecolhido() {
		return tarefas.stream().allMatch(TarefaDeRecolhimento::concluida);
	}

	private void exigirNaoEncerrado() {
		validState(etapa != EtapaRecall.ENCERRADO, "O recall está encerrado");
	}

	public RecallId getId() {
		return id;
	}

	public OrigemRecall getOrigem() {
		return origem;
	}

	public SkuId getSku() {
		return sku;
	}

	public String getMotivo() {
		return motivo;
	}

	public LocalDateTime getAbertura() {
		return abertura;
	}

	public EtapaRecall getEtapa() {
		return etapa;
	}

	public List<TarefaDeRecolhimento> getTarefas() {
		return Collections.unmodifiableList(tarefas);
	}

	public List<LoteId> getLotes() {
		return tarefas.stream().map(TarefaDeRecolhimento::getLote).toList();
	}

	/** Destino final; nulo enquanto o gerente não escolher. */
	public DestinoFinal getDestinoFinal() {
		return destinoFinal;
	}

	/** Data do encerramento; nula enquanto o recall não for encerrado. */
	public LocalDateTime getEncerramento() {
		return encerramento;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof Recall outro && id.equals(outro.id);
	}

	@Override
	public int hashCode() {
		return id.hashCode();
	}

	@Override
	public String toString() {
		return id.toString();
	}
}
