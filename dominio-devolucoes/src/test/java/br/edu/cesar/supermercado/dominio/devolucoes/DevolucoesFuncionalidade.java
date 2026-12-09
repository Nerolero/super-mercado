package br.edu.cesar.supermercado.dominio.devolucoes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import br.edu.cesar.supermercado.dominio.compartilhado.DestinacaoDevolucao;
import br.edu.cesar.supermercado.dominio.compartilhado.DevolucaoAoCdEnviada;
import br.edu.cesar.supermercado.dominio.compartilhado.DevolucaoDeClienteDestinada;
import br.edu.cesar.supermercado.dominio.compartilhado.EventoBarramento;
import br.edu.cesar.supermercado.dominio.compartilhado.EventoObservador;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.compartilhado.VendaId;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.DevolucaoAoCdId;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.DevolucaoAoCdServico;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.LoteParaDevolucao;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.SituacaoDevolucaoAoCd;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente.DevolucaoDeClienteId;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente.DevolucaoDeClienteServico;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente.MotivoDevolucao;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente.VendaOriginal;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

/** Passos das funcionalidades Devoluções de Cliente (B2C) e Devoluções ao CD (B2B). */
public class DevolucoesFuncionalidade implements EventoBarramento {
	private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	private final RepositorioDeDevolucoes repositorio = new RepositorioDeDevolucoes();
	private final List<Object> eventos = new ArrayList<>();
	private final DevolucaoDeClienteServico devolucaoDeClienteServico = new DevolucaoDeClienteServico(repositorio,
			repositorio, this);
	private final DevolucaoAoCdServico devolucaoAoCdServico = new DevolucaoAoCdServico(repositorio, repositorio,
			this);

	private LocalDateTime agora;
	private RuntimeException excecao;

	@Override
	public <E> void adicionar(EventoObservador<E> observador) {
	}

	@Override
	public void postar(Object evento) {
		eventos.add(evento);
	}

	@Dado("^que a data da devolução é (\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2})$")
	public void queADataDaDevolucaoE(String dataHora) {
		agora = LocalDateTime.parse(dataHora, DATA_HORA);
	}

	// ---------------------------------------------------------------- B2C

	@Dado("que existem as vendas:")
	public void queExistemAsVendas(List<Map<String, String>> linhas) {
		for (var linha : linhas) {
			var id = new VendaId(linha.get("venda"));
			repositorio.vendas.put(id, new VendaOriginal(id, LocalDate.parse(linha.get("data"), DATA),
					"CONCLUIDA".equals(linha.get("situação")), List.of()));
		}
	}

	@Dado("que as vendas têm os itens:")
	public void queAsVendasTemOsItens(List<Map<String, String>> linhas) {
		for (var linha : linhas) {
			repositorio.adicionarItem(new VendaId(linha.get("venda")), new VendaOriginal.ItemVendido(
					new SkuId(linha.get("SKU")), new LoteId(linha.get("lote")), Integer.parseInt(linha.get("quantidade"))));
		}
	}

	@Dado("que a devolução {string} de {int} unidades do lote {string} da venda {string} foi registrada")
	public void queADevolucaoFoiRegistrada(String id, int quantidade, String lote, String venda) {
		devolucaoDeClienteServico.registrar(new DevolucaoDeClienteId(id), new VendaId(venda), new LoteId(lote),
				quantidade, MotivoDevolucao.DEFEITO, agora);
	}

	@Dado("que a destinação da devolução {string} foi {string}")
	public void queADestinacaoFoi(String id, String destinacao) {
		devolucaoDeClienteServico.definirDestinacao(new DevolucaoDeClienteId(id),
				DestinacaoDevolucao.valueOf(destinacao), agora);
		eventos.clear();
	}

	@Quando("o gerente registra a devolução {string} de {int} unidades do lote {string} da venda {string} por {string}")
	public void oGerenteRegistraADevolucao(String id, int quantidade, String lote, String venda, String motivo) {
		tentar(() -> devolucaoDeClienteServico.registrar(new DevolucaoDeClienteId(id), new VendaId(venda),
				new LoteId(lote), quantidade, MotivoDevolucao.valueOf(motivo), agora));
	}

	@Quando("o gerente registra a devolução {string} de {int} unidades do lote {string} da venda {string} sem motivo")
	public void oGerenteRegistraADevolucaoSemMotivo(String id, int quantidade, String lote, String venda) {
		tentar(() -> devolucaoDeClienteServico.registrar(new DevolucaoDeClienteId(id), new VendaId(venda),
				new LoteId(lote), quantidade, null, agora));
	}

	@Quando("o gerente define a destinação {string} para a devolução {string}")
	public void oGerenteDefineADestinacao(String destinacao, String id) {
		tentar(() -> devolucaoDeClienteServico.definirDestinacao(new DevolucaoDeClienteId(id),
				DestinacaoDevolucao.valueOf(destinacao), agora));
	}

	@Então("a devolução {string} fica registrada com {int} unidades do SKU {string} aguardando a destinação")
	public void aDevolucaoFicaRegistrada(String id, int quantidade, String sku) {
		var devolucao = repositorio.obter(new DevolucaoDeClienteId(id)).orElseThrow();
		assertEquals(quantidade, devolucao.getQuantidade());
		assertEquals(new SkuId(sku), devolucao.getSku());
		assertEquals(agora, devolucao.getRegistradaEm());
		assertTrue(devolucao.aguardandoDestinacao());
		assertNull(devolucao.getDestinacao());
	}

	@Então("a devolução {string} fica com a destinação {string}")
	public void aDevolucaoFicaComADestinacao(String id, String destinacao) {
		var devolucao = repositorio.obter(new DevolucaoDeClienteId(id)).orElseThrow();
		assertEquals(DestinacaoDevolucao.valueOf(destinacao), devolucao.getDestinacao());
	}

	@Então("é publicado que {int} unidades do lote {string} da venda {string} têm a destinação {string}")
	public void ePublicadaADestinacao(int quantidade, String lote, String venda, String destinacao) {
		var publicados = eventos.stream().filter(DevolucaoDeClienteDestinada.class::isInstance)
				.map(DevolucaoDeClienteDestinada.class::cast).toList();
		assertEquals(1, publicados.size());
		var evento = publicados.get(0);
		assertEquals(quantidade, evento.getQuantidade());
		assertEquals(new LoteId(lote), evento.getLote());
		assertEquals(new VendaId(venda), evento.getVenda());
		assertEquals(DestinacaoDevolucao.valueOf(destinacao), evento.getDestinacao());
	}

	// ---------------------------------------------------------------- B2B

	@Dado("que Rastreabilidade tem os lotes:")
	public void queRastreabilidadeTemOsLotes(List<Map<String, String>> linhas) {
		for (var linha : linhas) {
			var numero = linha.get("lote");
			repositorio.lotes.put(new LoteId(numero), new LoteParaDevolucao(new LoteId(numero),
					new SkuId(linha.get("SKU")), numero, Integer.parseInt(linha.get("quantidade")),
					"EM_QUARENTENA".equals(linha.get("situação"))));
		}
	}

	@Dado("que existe a devolução ao CD {string} com {int} unidades do lote {string}")
	public void queExisteADevolucaoAoCd(String id, int quantidade, String lote) {
		devolucaoAoCdServico.abrir(new DevolucaoAoCdId(id), "Recall RC-2026-0412", Map.of(new LoteId(lote), quantidade),
				agora);
	}

	@Quando("o gerente abre a devolução ao CD {string} pelo motivo {string} com os lotes:")
	public void oGerenteAbreADevolucaoAoCd(String id, String motivo, List<Map<String, String>> linhas) {
		var quantidades = new LinkedHashMap<LoteId, Integer>();
		linhas.forEach(linha -> quantidades.put(new LoteId(linha.get("lote")), Integer.parseInt(linha.get("quantidade"))));
		tentar(() -> devolucaoAoCdServico.abrir(new DevolucaoAoCdId(id), motivo, quantidades, agora));
	}

	@Quando("o gerente abre a devolução ao CD {string} pelo motivo {string} sem lotes")
	public void oGerenteAbreADevolucaoAoCdSemLotes(String id, String motivo) {
		tentar(() -> devolucaoAoCdServico.abrir(new DevolucaoAoCdId(id), motivo, Map.of(), agora));
	}

	@Quando("o gerente envia a devolução ao CD {string}")
	public void oGerenteEnviaADevolucaoAoCd(String id) {
		tentar(() -> devolucaoAoCdServico.enviar(new DevolucaoAoCdId(id), agora));
	}

	@Quando("o gerente conclui a devolução ao CD {string}")
	public void oGerenteConcluiADevolucaoAoCd(String id) {
		tentar(() -> devolucaoAoCdServico.concluir(new DevolucaoAoCdId(id), agora));
	}

	@Então("a devolução ao CD {string} fica {string} com {int} unidades")
	public void aDevolucaoAoCdFica(String id, String situacao, int unidades) {
		var devolucao = repositorio.obter(new DevolucaoAoCdId(id)).orElseThrow();
		assertEquals(SituacaoDevolucaoAoCd.valueOf(situacao), devolucao.getSituacao());
		assertEquals(unidades, devolucao.getQuantidadeTotal());
	}

	@Então("^a devolução ao CD \"([^\"]*)\" fica \"([^\"]*)\" com a guia \"([^\"]*)\" de (\\d{2}/\\d{2}/\\d{4})$")
	public void aDevolucaoAoCdFicaComAGuia(String id, String situacao, String guia, String data) {
		var devolucao = repositorio.obter(new DevolucaoAoCdId(id)).orElseThrow();
		assertEquals(SituacaoDevolucaoAoCd.valueOf(situacao), devolucao.getSituacao());
		assertNotNull(devolucao.getGuia());
		assertEquals(guia, devolucao.getGuia().getNumero());
		assertEquals(LocalDate.parse(data, DATA), devolucao.getGuia().getData());
	}

	@Então("é publicado o envio ao CD da guia {string} com os itens:")
	public void ePublicadoOEnvioAoCd(String guia, List<Map<String, String>> linhas) {
		var publicados = eventos.stream().filter(DevolucaoAoCdEnviada.class::isInstance)
				.map(DevolucaoAoCdEnviada.class::cast).toList();
		assertEquals(1, publicados.size());
		var evento = publicados.get(0);
		assertEquals(guia, evento.getGuia());
		var itens = linhas.stream().map(linha -> new DevolucaoAoCdEnviada.Item(new LoteId(linha.get("lote")),
				Integer.parseInt(linha.get("quantidade")))).toList();
		assertEquals(itens, evento.getItens());
	}

	// ---------------------------------------------------------------- comum

	@Então("a devolução é recusada com a mensagem {string}")
	public void aDevolucaoERecusada(String mensagem) {
		assertNotNull(excecao, "A operação deveria ter sido recusada");
		assertEquals(mensagem, excecao.getMessage());
		excecao = null;
	}

	private void tentar(Runnable acao) {
		try {
			acao.run();
		} catch (IllegalArgumentException | IllegalStateException | NullPointerException e) {
			excecao = e;
		}
	}
}
