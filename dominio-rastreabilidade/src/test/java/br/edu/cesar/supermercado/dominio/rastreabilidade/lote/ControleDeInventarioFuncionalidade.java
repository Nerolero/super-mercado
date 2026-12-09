package br.edu.cesar.supermercado.dominio.rastreabilidade.lote;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.rastreabilidade.RastreabilidadeFuncionalidade;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

public class ControleDeInventarioFuncionalidade extends RastreabilidadeFuncionalidade {
	private SkuId sku;
	private RuntimeException excecao;

	@Dado("que em {word} o SKU {string} tem os lotes:")
	public void queEmOSkuTemOsLotes(String data, String sku, List<Map<String, String>> linhas) {
		definirHoje(data(data));
		this.sku = new SkuId(sku);
		for (var linha : linhas) {
			repositorio.salvar(new Lote(new LoteId(UUID.randomUUID().toString()), linha.get("lote"), this.sku,
					data(linha.get("validade")), Integer.parseInt(linha.get("quantidade"))));
		}
	}

	@Quando("o gerente ajusta a quantidade do lote {string} para {int}")
	public void oGerenteAjustaAQuantidade(String numero, int quantidadeContada) {
		try {
			loteServico.ajustarQuantidade(lote(numero).getId(), quantidadeContada);
		} catch (IllegalArgumentException | IllegalStateException | NullPointerException e) {
			excecao = e;
		}
	}

	@Quando("o gerente dá baixa por perda de {int} unidades do lote {string} com motivo {string}")
	public void oGerenteDaBaixaPorPerda(int quantidade, String numero, String motivo) {
		try {
			loteServico.baixarPorPerda(lote(numero).getId(), quantidade, motivo(motivo));
		} catch (IllegalArgumentException | IllegalStateException | NullPointerException e) {
			excecao = e;
		}
	}

	@Então("o lote {string} fica com quantidade {int} e situação {string}")
	public void oLoteFicaComQuantidadeESituacao(String numero, int quantidade, String situacao) {
		var lote = lote(numero);
		assertEquals(quantidade, lote.getQuantidade());
		assertEquals(SituacaoLote.valueOf(situacao), lote.situacao(hoje));
	}

	@Então("o lote {string} tem as movimentações:")
	public void oLoteTemAsMovimentacoes(String numero, List<Map<String, String>> linhas) {
		var esperadas = linhas.stream().map(l -> l.get("tipo") + " " + l.get("quantidade") + " " + texto(l.get("motivo")))
				.toList();
		var obtidas = lote(numero).getMovimentacoes().stream().map(m -> switch (m) {
			case AjusteDeInventario a -> "AJUSTE " + a.getQuantidade() + " ";
			case BaixaPorPerda b -> "BAIXA " + b.getQuantidade() + " " + b.getMotivo();
			case BaixaPorVenda v -> "VENDA " + v.getQuantidade() + " ";
			case BaixaPorDevolucaoAoCd d -> "DEVOLUCAO_AO_CD " + d.getQuantidade() + " ";
			case RetornoDeCliente r -> "RETORNO_DE_CLIENTE " + r.getQuantidade() + " ";
			case Descarte d -> "DESCARTE " + d.getQuantidade() + " ";
		}).toList();
		assertEquals(esperadas, obtidas);
	}

	@Então("a movimentação é recusada com a mensagem {string}")
	public void aMovimentacaoERecusada(String mensagem) {
		assertNotNull(excecao, "A movimentação deveria ter sido recusada");
		assertEquals(mensagem, excecao.getMessage());
	}

	@Então("o lote {string} fica com quantidade {int} e nenhuma movimentação")
	public void oLoteFicaComQuantidadeENenhumaMovimentacao(String numero, int quantidade) {
		var lote = lote(numero);
		assertEquals(quantidade, lote.getQuantidade());
		assertTrue(lote.getMovimentacoes().isEmpty());
	}

	// ---- situacao_do_lote.feature: reações a Vendas, Recall e Devoluções (mesmo estado do Contexto acima)

	@Dado("que o lote {string} está em quarentena")
	public void queOLoteEstaEmQuarentena(String numero) {
		loteServico.colocarEmQuarentena(lote(numero).getId());
	}

	@Quando("o PDV vende {int} unidades do lote {string}")
	public void oPdvVendeUnidadesDoLote(int quantidade, String numero) {
		tentar(() -> loteServico.darBaixa(lote(numero).getId(), quantidade));
	}

	@Quando("o lote {string} entra em quarentena")
	public void oLoteEntraEmQuarentena(String numero) {
		tentar(() -> loteServico.colocarEmQuarentena(lote(numero).getId()));
	}

	@Quando("o lote {string} sai da quarentena")
	public void oLoteSaiDaQuarentena(String numero) {
		tentar(() -> loteServico.retirarDaQuarentena(lote(numero).getId()));
	}

	@Quando("o lote {string} é descartado")
	public void oLoteEDescartado(String numero) {
		tentar(() -> loteServico.descartar(lote(numero).getId()));
	}

	@Quando("{int} unidades do lote {string} são devolvidas ao CD")
	public void unidadesDoLoteSaoDevolvidasAoCd(int quantidade, String numero) {
		tentar(() -> loteServico.devolverAoCd(lote(numero).getId(), quantidade));
	}

	@Quando("o cliente devolve {int} unidades do lote {string} ao estoque")
	public void oClienteDevolveUnidadesAoEstoque(int quantidade, String numero) {
		tentar(() -> loteServico.retornarAoEstoque(lote(numero).getId(), quantidade));
	}

	@Então("o lote {string} está disponível para venda")
	public void oLoteEstaDisponivelParaVenda(String numero) {
		assertTrue(lote(numero).disponivelParaVenda(hoje));
	}

	@Então("o lote {string} não está disponível para venda")
	public void oLoteNaoEstaDisponivelParaVenda(String numero) {
		assertFalse(lote(numero).disponivelParaVenda(hoje));
	}

	@Então("a ordem de saída do SKU {string} tem só os lotes {string}")
	public void aOrdemDeSaidaTemSoOsLotes(String sku, String numeros) {
		var obtidos = new ArrayList<String>();
		for (var lote : loteServico.ordemDeSaida(new SkuId(sku))) {
			obtidos.add(lote.getNumero());
		}
		assertEquals(List.of(numeros.split(",\\s*")), obtidos);
	}

	private void tentar(Runnable acao) {
		try {
			acao.run();
		} catch (IllegalArgumentException | IllegalStateException | NullPointerException e) {
			excecao = e;
		}
	}

	private static MotivoPerda motivo(String texto) {
		return texto.isBlank() ? null : MotivoPerda.valueOf(texto);
	}

	private static String texto(String celula) {
		return celula == null ? "" : celula;
	}

	private Lote lote(String numero) {
		return repositorio.pesquisarPorSku(sku).stream().filter(l -> l.getNumero().equals(numero)).findFirst()
				.orElseThrow(() -> new AssertionError("Lote " + numero + " não encontrado"));
	}
}
