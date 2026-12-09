package br.edu.cesar.supermercado.apresentacao.rastreabilidade.lote;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Observadores do Lote de ponta a ponta (D81–D83): os comandos de Vendas, Recall e Devoluções publicam eventos e o
 * Lote real (JPA/H2) muda quantidade, situação e movimentações. Cada teste usa um SKU diferente.
 */
@SpringBootTest
@AutoConfigureMockMvc
class IntegracaoDoLoteTest {
	@Autowired
	MockMvc mvc;

	@Autowired
	ObjectMapper json;

	private ResultActions executar(String caminho, Object corpo) throws Exception {
		return mvc.perform(post(caminho).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(corpo)));
	}

	private String texto(ResultActions resultado) throws Exception {
		return resultado.andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
	}

	private String id(ResultActions resultado) throws Exception {
		return json.readTree(texto(resultado)).get("id").asText();
	}

	private String cadastrarSkuComLote(String gtin, String numero, int quantidade) throws Exception {
		executar("/backend/sku/cadastrar", Map.of("gtin", gtin, "descricao", "Produto " + gtin, "ncm", "04011010",
				"unidadeDeMedida", "UN", "categoria", "LATICINIOS", "tags", List.of(), "precoDeVenda", "4.00"))
				.andExpect(status().isOk());
		return texto(executar("/backend/lote/registrar", Map.of("sku", gtin, "numero", numero, "validade",
				LocalDate.now().plusDays(30).toString(), "quantidade", quantidade)));
	}

	private void conferirLote(String sku, int quantidade, String situacao) throws Exception {
		mvc.perform(get("/backend/lote/pesquisa").param("sku", sku)).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].quantidade").value(quantidade))
				.andExpect(jsonPath("$[0].situacao").value(situacao));
	}

	private void encerrarRecall(String numero, String sku, String lote, int quantidade, String destino)
			throws Exception {
		executar("/backend/recall/criacao", Map.of("numero", numero, "origem", "FABRICANTE", "sku", sku, "motivo",
				"Lote contaminado", "lotes", List.of(lote))).andExpect(status().isOk());
		executar("/backend/recall/" + numero + "/recolhimento", Map.of("lote", lote, "quantidade", quantidade))
				.andExpect(status().isOk());
		executar("/backend/recall/" + numero + "/destino", Map.of("destino", destino)).andExpect(status().isOk());
		executar("/backend/recall/" + numero + "/encerramento", Map.of()).andExpect(status().isOk());
	}

	@Test
	void vendaDaBaixaEDevolucaoDeClienteVoltaAoEstoque() throws Exception {
		var lote = cadastrarSkuComLote("7890000000062", "V-01", 40);

		var venda = id(executar("/backend/venda/abertura", Map.of("operador", "U-0001")));
		executar("/backend/venda/" + venda + "/item", Map.of("gtin", "7890000000062", "quantidade", 3))
				.andExpect(status().isOk());
		executar("/backend/venda/" + venda + "/fechamento", Map.of("formaPagamento", "DINHEIRO"))
				.andExpect(status().isOk());
		conferirLote("7890000000062", 37, "ATIVO");

		var devolucao = id(executar("/backend/devolucao-de-cliente/criacao",
				Map.of("venda", venda, "lote", lote, "quantidade", 1, "motivo", "ARREPENDIMENTO")));
		executar("/backend/devolucao-de-cliente/" + devolucao + "/destinacao",
				Map.of("destinacao", "RETORNAR_AO_ESTOQUE")).andExpect(status().isOk());
		conferirLote("7890000000062", 38, "ATIVO");

		mvc.perform(get("/backend/lote/{id}/movimentacoes", lote)).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].tipo").value("VENDA")).andExpect(jsonPath("$[0].quantidade").value(3))
				.andExpect(jsonPath("$[1].tipo").value("RETORNO_DE_CLIENTE"))
				.andExpect(jsonPath("$[1].quantidade").value(1));
	}

	@Test
	void recallComDestruicaoDescartaOLote() throws Exception {
		var lote = cadastrarSkuComLote("7890000000079", "R-01", 12);

		encerrarRecall("RC-LOTE-1", "7890000000079", lote, 12, "DESTRUICAO");

		conferirLote("7890000000079", 0, "DESCARTADO");
		mvc.perform(get("/backend/lote/ordem-de-saida").param("sku", "7890000000079")).andExpect(status().isOk())
				.andExpect(jsonPath("$").isEmpty());
	}

	@Test
	void recallComDevolucaoAoCdFicaEmQuarentenaAteOEnvio() throws Exception {
		var lote = cadastrarSkuComLote("7890000000086", "D-01", 20);

		encerrarRecall("RC-LOTE-2", "7890000000086", lote, 20, "DEVOLUCAO_AO_CD");
		conferirLote("7890000000086", 20, "EM_QUARENTENA");

		var devolucao = id(executar("/backend/devolucao-ao-cd/criacao",
				Map.of("motivo", "Recall RC-LOTE-2", "itens", List.of(Map.of("lote", lote, "quantidade", 20)))));
		mvc.perform(post("/backend/devolucao-ao-cd/" + devolucao + "/envio")).andExpect(status().isOk());

		conferirLote("7890000000086", 0, "DEVOLVIDO");
	}
}
