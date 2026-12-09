package br.edu.cesar.supermercado.dominio.rastreabilidade.lote;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
