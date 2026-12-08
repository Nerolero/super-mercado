package br.edu.cesar.supermercado.apresentacao;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Integração das funcionalidades do Tomás de ponta a ponta (REST → aplicação → domínio → JPA/H2 → eventos), usando
 * os lotes e SKUs de exemplo da infraestrutura provisória. Cada teste usa um SKU diferente para não depender da
 * ordem de execução.
 */
@SpringBootTest
@AutoConfigureMockMvc
class FuncionalidadesDoTomasTest {
	@Autowired
	MockMvc mvc;

	@Autowired
	ObjectMapper json;

	@Value("${acesso.gerente-inicial.login}")
	String loginDoGerente;

	@Value("${acesso.gerente-inicial.senha}")
	String senhaDoGerente;

	private ResultActions executar(String caminho, Object corpo) throws Exception {
		return mvc.perform(post(caminho).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(corpo)));
	}

	private JsonNode lerJson(ResultActions resultado) throws Exception {
		return json.readTree(resultado.andReturn().getResponse().getContentAsString());
	}

	@Test
	void autenticacaoEPerfis() throws Exception {
		executar("/backend/usuario/autenticacao",
				Map.of("login", loginDoGerente, "senha", senhaDoGerente))
				.andExpect(status().isOk()).andExpect(jsonPath("$.perfil").value("GERENTE"));

		executar("/backend/usuario/autenticacao", Map.of("login", loginDoGerente, "senha", "errada123"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.mensagem").value("Login ou senha inválidos"));

		var id = lerJson(executar("/backend/usuario/criacao",
				Map.of("login", "caixa.teste", "nome", "Caixa de teste", "perfil", "CAIXA", "senha", "caixa123"))
				.andExpect(status().isOk())).get("id").asText();

		executar("/backend/usuario/autenticacao", Map.of("login", "caixa.teste", "senha", "caixa123"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.perfil").value("CAIXA"));

		mvc.perform(post("/backend/usuario/" + id + "/inativacao")).andExpect(status().isOk());
		executar("/backend/usuario/autenticacao", Map.of("login", "caixa.teste", "senha", "caixa123"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.mensagem").value("Usuário inativo"));

		mvc.perform(get("/backend/usuario/pesquisa")).andExpect(status().isOk())
				.andExpect(jsonPath("$[*].login", hasItem("caixa.teste")));
	}

	@Test
	void vendaNoPdvEDevolucaoDeCliente() throws Exception {
		var venda = lerJson(executar("/backend/venda/abertura", Map.of("operador", "U-0001"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.situacao").value("ABERTA"))).get("id").asText();

		// Leite (SKU-001): o lote que vence primeiro (L-001) sai antes (FEFO)
		executar("/backend/venda/" + venda + "/item", Map.of("gtin", "7890000000011", "quantidade", 3))
				.andExpect(status().isOk()).andExpect(jsonPath("$.itens[0].lote").value("L-001"))
				.andExpect(jsonPath("$.total").value(16.47));

		executar("/backend/venda/" + venda + "/fechamento", Map.of()).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensagem").value("Escolha a forma de pagamento para fechar a venda"));

		executar("/backend/venda/" + venda + "/fechamento", Map.of("formaPagamento", "PIX"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.situacao").value("CONCLUIDA"))
				.andExpect(jsonPath("$.cupomEmitidoEm").isNotEmpty());

		var devolucao = lerJson(executar("/backend/devolucao-de-cliente/criacao",
				Map.of("venda", venda, "lote", "L-001", "quantidade", 1, "motivo", "ARREPENDIMENTO"))
				.andExpect(status().isOk())).get("id").asText();

		executar("/backend/devolucao-de-cliente/criacao",
				Map.of("venda", venda, "lote", "L-001", "quantidade", 3, "motivo", "DEFEITO"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensagem").value("A quantidade passa do vendido menos o já devolvido (2)"));

		executar("/backend/devolucao-de-cliente/" + devolucao + "/destinacao",
				Map.of("destinacao", "RETORNAR_AO_ESTOQUE")).andExpect(status().isOk());

		var hoje = LocalDate.now();
		mvc.perform(get("/backend/relatorio/vendas").param("inicio", hoje.toString()).param("fim", hoje.toString()))
				.andExpect(status().isOk()).andExpect(jsonPath("$.vendasConcluidas", greaterThanOrEqualTo(1)));
		mvc.perform(get("/backend/relatorio/devolucoes").param("inicio", hoje.toString()).param("fim", hoje.toString()))
				.andExpect(status().isOk()).andExpect(jsonPath("$.devolucoes", greaterThanOrEqualTo(1)));
		mvc.perform(get("/backend/venda/pesquisa").param("inicio", hoje.toString()).param("fim", hoje.toString()))
				.andExpect(status().isOk()).andExpect(jsonPath("$[*].id", hasItem(venda)));
	}

	@Test
	void recallBloqueiaOLoteNoPdvEVaiParaODevolucaoAoCd() throws Exception {
		mvc.perform(get("/backend/recall/lotes-do-sku").param("sku", "SKU-003")).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].lote").value("L-004")).andExpect(jsonPath("$[0].quantidade").value(30));

		executar("/backend/recall/criacao", Map.of("numero", "RC-TESTE-1", "origem", "ANVISA", "sku",
				"SKU-003", "motivo", "Contaminação", "lotes", List.of("L-004"))).andExpect(status().isOk());

		// O lote em quarentena não é vendido
		var venda = lerJson(executar("/backend/venda/abertura", Map.of("operador", "U-0001"))).get("id")
				.asText();
		executar("/backend/venda/" + venda + "/item", Map.of("gtin", "7890000000035", "quantidade", 1))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensagem").value("Feijão carioca 1kg: nenhum lote disponível para venda"));

		executar("/backend/recall/RC-TESTE-1/encerramento", Map.of()).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensagem")
						.value("Para encerrar, recolha todas as unidades e escolha o destino final"));
		executar("/backend/recall/RC-TESTE-1/recolhimento", Map.of("lote", "L-004", "quantidade", 30))
				.andExpect(status().isOk());
		executar("/backend/recall/RC-TESTE-1/destino", Map.of("destino", "DEVOLUCAO_AO_CD"))
				.andExpect(status().isOk());
		executar("/backend/recall/RC-TESTE-1/encerramento", Map.of()).andExpect(status().isOk());
		mvc.perform(get("/backend/recall/pesquisa")).andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.id == 'RC-TESTE-1')].etapa", hasItem("ENCERRADO")));

		mvc.perform(get("/backend/devolucao-ao-cd/lotes-em-quarentena")).andExpect(status().isOk())
				.andExpect(jsonPath("$[*].lote", hasItem("L-004")));
		var devolucao = lerJson(executar("/backend/devolucao-ao-cd/criacao", Map.of("motivo",
				"Recall RC-TESTE-1", "itens", List.of(Map.of("lote", "L-004", "quantidade", 30))))
				.andExpect(status().isOk())).get("id").asText();
		mvc.perform(post("/backend/devolucao-ao-cd/" + devolucao + "/conclusao")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensagem").value("Envie a devolução ao CD antes de concluir"));
		mvc.perform(post("/backend/devolucao-ao-cd/" + devolucao + "/envio")).andExpect(status().isOk());
		mvc.perform(post("/backend/devolucao-ao-cd/" + devolucao + "/conclusao")).andExpect(status().isOk());
		mvc.perform(get("/backend/devolucao-ao-cd/pesquisa")).andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.id == '" + devolucao + "')].guia", hasItem("GD-" + devolucao)))
				.andExpect(jsonPath("$[?(@.id == '" + devolucao + "')].situacao", hasItem("CONCLUIDA")));

		// Depois de enviado ao CD, o lote sai da quarentena da loja
		mvc.perform(get("/backend/devolucao-ao-cd/lotes-em-quarentena")).andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.lote == 'L-004')]").isEmpty());
	}

	@Test
	void auditoriaDoEdrELeituraSemExecucoesAteOWilliamTerminar() throws Exception {
		var hoje = LocalDate.now().toString();
		mvc.perform(get("/backend/auditoria/pesquisa").param("inicio", hoje).param("fim", hoje))
				.andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
	}
}
