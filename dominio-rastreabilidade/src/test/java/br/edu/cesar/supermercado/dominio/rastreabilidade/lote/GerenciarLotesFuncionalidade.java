package br.edu.cesar.supermercado.dominio.rastreabilidade.lote;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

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

public class GerenciarLotesFuncionalidade extends RastreabilidadeFuncionalidade {
	private RuntimeException excecao;
	private OrdemDeSaida ordemDeSaida;

	@Dado("que hoje é {word}")
	public void queHojeE(String data) {
		definirHoje(data(data));
	}

	@Dado("que o SKU {string} tem os lotes:")
	public void queOSkuTemOsLotes(String sku, List<Map<String, String>> linhas) {
		for (var linha : linhas) {
			repositorio.salvar(new Lote(new LoteId(UUID.randomUUID().toString()), linha.get("lote"), new SkuId(sku),
					data(linha.get("validade")), Integer.parseInt(linha.get("quantidade"))));
		}
	}

	@Quando("o gerente cadastra o lote {string} do SKU {string} com validade {word} e quantidade {int}")
	public void oGerenteCadastraOLote(String numero, String sku, String validade, int quantidade) {
		try {
			loteServico.registrar(new SkuId(sku), numero, data(validade), quantidade);
		} catch (IllegalArgumentException | IllegalStateException | NullPointerException e) {
			excecao = e;
		}
	}

	@Então("o lote {string} do SKU {string} fica cadastrado com validade {word} e quantidade {int}")
	public void oLoteFicaCadastrado(String numero, String sku, String validade, int quantidade) {
		var lote = lote(numero, sku);
		assertEquals(data(validade), lote.getValidade());
		assertEquals(quantidade, lote.getQuantidade());
	}

	@Então("o lote {string} do SKU {string} tem situação {string}")
	public void oLoteTemSituacao(String numero, String sku, String situacao) {
		assertEquals(SituacaoLote.valueOf(situacao), lote(numero, sku).situacao(hoje));
	}

	@Então("a operação é recusada com a mensagem {string}")
	public void aOperacaoERecusada(String mensagem) {
		assertNotNull(excecao, "A operação deveria ter sido recusada");
		assertEquals(mensagem, excecao.getMessage());
	}

	@Quando("o gerente consulta a ordem de saída do SKU {string}")
	public void oGerenteConsultaAOrdemDeSaida(String sku) {
		ordemDeSaida = loteServico.ordemDeSaida(new SkuId(sku));
	}

	@Então("a ordem de saída é:")
	public void aOrdemDeSaidaE(List<Map<String, String>> linhas) {
		var esperados = linhas.stream().map(linha -> linha.get("lote")).toList();
		var obtidos = new ArrayList<String>();
		for (var lote : ordemDeSaida) {
			obtidos.add(lote.getNumero());
		}
		assertEquals(esperados, obtidos);
	}

	@Então("a ordem de saída está vazia")
	public void aOrdemDeSaidaEstaVazia() {
		assertFalse(ordemDeSaida.iterator().hasNext());
	}

	private Lote lote(String numero, String sku) {
		return repositorio.pesquisarPorSku(new SkuId(sku)).stream().filter(l -> l.getNumero().equals(numero))
				.findFirst().orElseThrow(() -> new AssertionError("Lote " + numero + " não encontrado"));
	}
}
