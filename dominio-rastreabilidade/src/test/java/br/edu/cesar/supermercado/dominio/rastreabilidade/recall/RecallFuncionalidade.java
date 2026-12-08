package br.edu.cesar.supermercado.dominio.rastreabilidade.recall;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import br.edu.cesar.supermercado.dominio.compartilhado.EventoBarramento;
import br.edu.cesar.supermercado.dominio.compartilhado.EventoObservador;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.compartilhado.DestinoFinal;
import br.edu.cesar.supermercado.dominio.compartilhado.RecallRegistrado;
import br.edu.cesar.supermercado.dominio.compartilhado.RecallEncerrado;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

/**
 * Passos da funcionalidade Gerenciar Recall. Os textos dos passos citam "recall" para não colidir com os passos
 * de Lotes (Luís), que ficam no pacote pai.
 */
public class RecallFuncionalidade implements EventoBarramento {
	private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	private final RepositorioDoRecall repositorio = new RepositorioDoRecall();
	private final List<Object> eventos = new ArrayList<>();
	private final RecallServico servico = new RecallServico(repositorio, repositorio, this);

	private LocalDateTime agora;
	private RuntimeException excecao;

	@Override
	public <E> void adicionar(EventoObservador<E> observador) {
	}

	@Override
	public void postar(Object evento) {
		eventos.add(evento);
	}

	@Dado("^que a data do recall é (\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2})$")
	public void queADataDoRecallE(String dataHora) {
		agora = LocalDateTime.parse(dataHora, DATA_HORA);
	}

	@Dado("que os lotes do SKU {string} recebidos do CD são:")
	public void queOsLotesDoSkuSao(String sku, List<Map<String, String>> linhas) {
		for (var linha : linhas) {
			var numero = linha.get("lote");
			repositorio.adicionar(new SkuId(sku), new LoteDoSku(new LoteId(numero), numero,
					LocalDate.parse(linha.get("validade"), DATA), Integer.parseInt(linha.get("quantidade"))));
		}
	}

	@Dado("que existe o recall {string} do SKU {string} com os lotes {string}")
	public void queExisteORecall(String recall, String sku, String lotes) {
		servico.registrar(new RecallId(recall), OrigemRecall.ANVISA, new SkuId(sku), "Contaminação por Listeria",
				lotes(lotes), agora);
		eventos.clear();
	}

	@Dado("que o gerente recolheu {int} unidades do lote {string} no recall {string}")
	public void queOGerenteRecolheu(int quantidade, String lote, String recall) {
		servico.registrarRecolhimento(new RecallId(recall), new LoteId(lote), quantidade);
	}

	@Dado("que o recall {string} foi encerrado com o destino {string}")
	public void queORecallFoiEncerrado(String recall, String destino) {
		servico.definirDestino(new RecallId(recall), DestinoFinal.valueOf(destino));
		servico.encerrar(new RecallId(recall), agora);
	}

	@Quando("o gerente registra o recall {string} da origem {string} para o SKU {string} com o motivo {string} e os lotes {string}")
	public void oGerenteRegistraORecall(String recall, String origem, String sku, String motivo, String lotes) {
		tentar(() -> servico.registrar(new RecallId(recall), OrigemRecall.valueOf(origem), new SkuId(sku), motivo,
				lotes(lotes), agora));
	}

	@Quando("o gerente registra o recall {string} da origem {string} para o SKU {string} com o motivo {string} sem lotes")
	public void oGerenteRegistraORecallSemLotes(String recall, String origem, String sku, String motivo) {
		tentar(() -> servico.registrar(new RecallId(recall), OrigemRecall.valueOf(origem), new SkuId(sku), motivo,
				List.of(), agora));
	}

	@Quando("o gerente registra {int} unidades recolhidas do lote {string} no recall {string}")
	public void oGerenteRegistraUnidadesRecolhidas(int quantidade, String lote, String recall) {
		tentar(() -> servico.registrarRecolhimento(new RecallId(recall), new LoteId(lote), quantidade));
	}

	@Quando("o gerente escolhe o destino final {string} para o recall {string}")
	public void oGerenteEscolheODestinoFinal(String destino, String recall) {
		tentar(() -> servico.definirDestino(new RecallId(recall), DestinoFinal.valueOf(destino)));
	}

	@Quando("o gerente encerra o recall {string}")
	public void oGerenteEncerraORecall(String recall) {
		excecao = null;
		tentar(() -> servico.encerrar(new RecallId(recall), agora));
	}

	@Então("o recall {string} fica na etapa {string}")
	public void oRecallFicaNaEtapa(String recall, String etapa) {
		assertEquals(EtapaRecall.valueOf(etapa), recall(recall).getEtapa());
	}

	@Então("o recall {string} fica na etapa {string} com a origem {string}")
	public void oRecallFicaNaEtapaComAOrigem(String recall, String etapa, String origem) {
		oRecallFicaNaEtapa(recall, etapa);
		assertEquals(OrigemRecall.valueOf(origem), recall(recall).getOrigem());
	}

	@Então("o recall {string} tem as tarefas de recolhimento:")
	public void oRecallTemAsTarefas(String recall, List<Map<String, String>> esperadas) {
		var tarefas = recall(recall).getTarefas();
		assertEquals(esperadas.size(), tarefas.size());
		for (int i = 0; i < esperadas.size(); i++) {
			var esperada = esperadas.get(i);
			var tarefa = tarefas.get(i);
			assertEquals(new LoteId(esperada.get("lote")), tarefa.getLote());
			assertEquals(Integer.parseInt(esperada.get("a recolher")), tarefa.getQuantidadeARecolher());
			assertEquals(Integer.parseInt(esperada.get("recolhida")), tarefa.getQuantidadeRecolhida());
		}
	}

	@Então("é publicado que os lotes {string} entram em quarentena pelo recall {string}")
	public void ePublicadoQueOsLotesEntramEmQuarentena(String lotes, String recall) {
		var registrados = eventos.stream().filter(RecallRegistrado.class::isInstance).map(RecallRegistrado.class::cast)
				.toList();
		assertEquals(1, registrados.size());
		assertEquals(recall, registrados.get(0).getRecall());
		assertEquals(lotes(lotes), registrados.get(0).getLotes());
	}

	@Então("é publicado o encerramento do recall {string} com o destino {string} para os lotes {string}")
	public void ePublicadoOEncerramento(String recall, String destino, String lotes) {
		var encerrados = eventos.stream().filter(RecallEncerrado.class::isInstance).map(RecallEncerrado.class::cast)
				.toList();
		assertEquals(1, encerrados.size());
		var evento = encerrados.get(0);
		assertEquals(recall, evento.getRecall());
		assertEquals(DestinoFinal.valueOf(destino), evento.getDestinoFinal());
		assertEquals(lotes(lotes), evento.getLotes());
	}

	@Então("o recall é recusado com a mensagem {string}")
	public void oRecallERecusado(String mensagem) {
		assertNotNull(excecao, "A operação deveria ter sido recusada");
		assertEquals(mensagem, excecao.getMessage());
		excecao = null;
	}

	@Então("nenhum lote entra em quarentena")
	public void nenhumLoteEntraEmQuarentena() {
		assertTrue(eventos.stream().noneMatch(RecallRegistrado.class::isInstance));
	}

	private Recall recall(String id) {
		return repositorio.obter(new RecallId(id)).orElseThrow();
	}

	private static List<LoteId> lotes(String lista) {
		return Arrays.stream(lista.split(",")).map(String::trim).filter(s -> !s.isEmpty()).map(LoteId::new).toList();
	}

	private void tentar(Runnable acao) {
		try {
			acao.run();
		} catch (IllegalArgumentException | IllegalStateException | NullPointerException e) {
			excecao = e;
		}
	}
}
