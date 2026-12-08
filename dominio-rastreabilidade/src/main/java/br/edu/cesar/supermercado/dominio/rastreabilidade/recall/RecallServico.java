package br.edu.cesar.supermercado.dominio.rastreabilidade.recall;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notEmpty;
import static org.apache.commons.lang3.Validate.notNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import br.edu.cesar.supermercado.dominio.compartilhado.EventoBarramento;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.compartilhado.DestinoFinal;

/**
 * Gerenciar Recall. Registrar confere o número único e se os lotes escolhidos são do SKU; a quantidade a
 * recolher de cada lote é a quantidade atual dele na loja.
 */
public class RecallServico {
	private final RecallRepositorio repositorio;
	private final ConsultaDeLotesDoSku lotes;
	private final EventoBarramento barramento;

	public RecallServico(RecallRepositorio repositorio, ConsultaDeLotesDoSku lotes, EventoBarramento barramento) {
		notNull(repositorio, "O repositório de recalls não pode ser nulo");
		notNull(lotes, "A consulta de lotes não pode ser nula");
		notNull(barramento, "O barramento de eventos não pode ser nulo");
		this.repositorio = repositorio;
		this.lotes = lotes;
		this.barramento = barramento;
	}

	public void registrar(RecallId id, OrigemRecall origem, SkuId sku, String motivo, List<LoteId> escolhidos,
			LocalDateTime agora) {
		notNull(id, "Informe o número do recall");
		notNull(origem, "Informe a origem do recall");
		notNull(sku, "Informe o SKU do recall");
		notNull(agora, "A data não pode ser nula");
		isTrue(repositorio.obter(id).isEmpty(), "Já existe um recall com este número");
		notEmpty(escolhidos, "Escolha ao menos um lote do SKU");

		var doSku = lotes.pesquisarPorSku(sku).stream()
				.collect(Collectors.toMap(LoteDoSku::id, Function.identity()));
		var tarefas = escolhidos.stream().distinct().map(lote -> {
			var encontrado = doSku.get(lote);
			isTrue(encontrado != null, "O lote %s não é do SKU do recall", lote);
			return new TarefaDeRecolhimento(lote, encontrado.quantidade());
		}).toList();

		var recall = new Recall(id, origem, sku, motivo, agora, tarefas);
		repositorio.salvar(recall);
		barramento.postar(recall.registrado());
	}

	public void registrarRecolhimento(RecallId id, LoteId lote, int quantidade) {
		var recall = obter(id);
		recall.registrarRecolhimento(lote, quantidade);
		repositorio.salvar(recall);
	}

	public void definirDestino(RecallId id, DestinoFinal destino) {
		var recall = obter(id);
		recall.definirDestino(destino);
		repositorio.salvar(recall);
	}

	public void encerrar(RecallId id, LocalDateTime agora) {
		var recall = obter(id);
		var evento = recall.encerrar(agora);
		repositorio.salvar(recall);
		barramento.postar(evento);
	}

	private Recall obter(RecallId id) {
		notNull(id, "Informe o número do recall");
		return repositorio.obter(id).orElseThrow(() -> new IllegalArgumentException("Recall não encontrado"));
	}
}
