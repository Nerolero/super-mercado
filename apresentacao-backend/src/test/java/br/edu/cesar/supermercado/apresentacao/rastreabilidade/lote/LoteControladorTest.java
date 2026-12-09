package br.edu.cesar.supermercado.apresentacao.rastreabilidade.lote;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Integração: REST → aplicação → domínio → JPA/H2 (Flyway), com o relógio fixado em 18/11/2026 (D49). */
@SpringBootTest(properties = "spring.main.allow-bean-definition-overriding=true")
@AutoConfigureMockMvc
class LoteControladorTest {
	@TestConfiguration
	static class Relogio {
		@Bean
		@Primary
		Clock relogio() {
			var zona = ZoneId.systemDefault();
			return Clock.fixed(LocalDate.of(2026, 11, 18).atStartOfDay(zona).toInstant(), zona);
		}
	}

	@Autowired
	MockMvc mvc;

	private void cadastrarSku(String gtin) throws Exception {
		mvc.perform(post("/backend/sku/cadastrar").contentType(MediaType.APPLICATION_JSON).content("""
				{"gtin":"%s","descricao":"Produto %s","ncm":"04011010","unidadeDeMedida":"UN",\
				"categoria":"LATICINIOS","tags":[],"precoDeVenda":4.00}""".formatted(gtin, gtin)))
				.andExpect(status().isOk());
	}

	private void recusarRegistro(String sku, String mensagem) throws Exception {
		mvc.perform(post("/backend/lote/registrar").contentType(MediaType.APPLICATION_JSON).content("""
				{"sku":"%s","numero":"L-X","validade":"2026-11-30","quantidade":5}""".formatted(sku)))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.mensagem").value(mensagem));
		mvc.perform(get("/backend/lote/pesquisa").param("sku", sku)).andExpect(jsonPath("$").isEmpty());
	}

	@Test
	void recusaLoteDeSkuNaoCadastrado() throws Exception {
		recusarRegistro("7890000000130", "SKU não encontrado");
	}

	@Test
	void recusaLoteDeSkuInativo() throws Exception {
		cadastrarSku("7890000000123");
		mvc.perform(post("/backend/sku/7890000000123/inativar")).andExpect(status().isOk());

		recusarRegistro("7890000000123", "SKU inativo");
	}

	private void registrar(String numero, String validade, int quantidade) throws Exception {
		mvc.perform(post("/backend/lote/registrar").contentType(MediaType.APPLICATION_JSON).content("""
				{"sku":"7890000000109","numero":"%s","validade":"%s","quantidade":%d}""".formatted(numero, validade,
				quantidade))).andExpect(status().isOk());
	}

	@Test
	void registraPesquisaEOrdenaPorFefo() throws Exception {
		cadastrarSku("7890000000109");
		registrar("L-B", "2026-11-25", 60);
		registrar("L-A", "2026-11-21", 120);
		registrar("L-C", "2026-11-21", 72);

		mvc.perform(get("/backend/lote/pesquisa").param("sku", "7890000000109")).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(3)).andExpect(jsonPath("$[0].numero").value("L-A"))
				.andExpect(jsonPath("$[0].situacao").value("ATIVO"));

		mvc.perform(get("/backend/lote/ordem-de-saida").param("sku", "7890000000109")).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].numero").value("L-A")).andExpect(jsonPath("$[1].numero").value("L-C"))
				.andExpect(jsonPath("$[2].numero").value("L-B")).andExpect(jsonPath("$[0].lote").doesNotExist());

		mvc.perform(post("/backend/lote/registrar").contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"sku":"7890000000109","numero":"L-A","validade":"2026-11-30","quantidade":5}"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensagem").value("Já existe um lote com este número para o SKU"));
	}

	@Test
	void ajustaEDaBaixaPorPerda() throws Exception {
		cadastrarSku("7890000000116");
		var id = mvc.perform(post("/backend/lote/registrar").contentType(MediaType.APPLICATION_JSON).content("""
				{"sku":"7890000000116","numero":"L-INV","validade":"2026-11-30","quantidade":120}"""))
				.andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

		mvc.perform(post("/backend/lote/{id}/ajustar-quantidade", id).contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"quantidade":115}""")).andExpect(status().isOk());
		mvc.perform(post("/backend/lote/{id}/baixar-por-perda", id).contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"quantidade":5,"motivo":"AVARIA"}""")).andExpect(status().isOk());

		mvc.perform(get("/backend/lote/pesquisa").param("sku", "7890000000116")).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].quantidade").value(110)).andExpect(jsonPath("$[0].situacao").value("ATIVO"));

		mvc.perform(get("/backend/lote/{id}/movimentacoes", id)).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2)).andExpect(jsonPath("$[0].tipo").value("AJUSTE"))
				.andExpect(jsonPath("$[0].quantidade").value(115)).andExpect(jsonPath("$[1].tipo").value("BAIXA"))
				.andExpect(jsonPath("$[1].motivo").value("AVARIA"));

		mvc.perform(get("/backend/lote/baixa-por-perda")).andExpect(status().isOk())
				.andExpect(jsonPath("$.motivos.length()").value(4));

		mvc.perform(post("/backend/lote/{id}/baixar-por-perda", id).contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"quantidade":111,"motivo":"FURTO"}""")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensagem")
						.value("A quantidade da baixa não pode ser maior que a quantidade do lote"));

		mvc.perform(post("/backend/lote/{id}/ajustar-quantidade", "inexistente").contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"quantidade":1}""")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensagem").value("Lote não encontrado"));
	}
}
