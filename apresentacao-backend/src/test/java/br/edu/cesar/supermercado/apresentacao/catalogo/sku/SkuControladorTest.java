package br.edu.cesar.supermercado.apresentacao.catalogo.sku;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Integração: REST → aplicação → domínio → JPA/H2 (Flyway V102/V103), Gerenciar Produtos. */
@SpringBootTest
@AutoConfigureMockMvc
class SkuControladorTest {
	private static final String LEITE = """
			{"gtin":"7891000100103","descricao":"Leite Integral 1L","ncm":"04011010","cest":"1701600",
			 "unidadeDeMedida":"UN","categoria":"LATICINIOS","tags":["PERECIVEL","ALTO_GIRO"],"precoDeVenda":5.49}""";

	@Autowired
	MockMvc mvc;

	@Test
	void cadastraEditaInativaEReativa() throws Exception {
		mvc.perform(get("/backend/sku/criacao")).andExpect(status().isOk())
				.andExpect(jsonPath("$.categorias.length()").value(6)).andExpect(jsonPath("$.unidades.length()").value(3));

		mvc.perform(post("/backend/sku/cadastrar").contentType(MediaType.APPLICATION_JSON).content(LEITE))
				.andExpect(status().isOk()).andExpect(content().string("7891000100103"));

		mvc.perform(get("/backend/sku/pesquisa").param("texto", "leite").param("situacao", "ATIVO"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value("7891000100103"))
				.andExpect(jsonPath("$[0].categoriaNome").value("Laticínios"))
				.andExpect(jsonPath("$[0].precoDeVenda").value(5.49));

		mvc.perform(post("/backend/sku/{id}/salvar", "7891000100103").contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"descricao":"Leite Integral 1L Caixa","ncm":"04011010","cest":"","unidadeDeMedida":"UN",
						 "categoria":"LATICINIOS","tags":["PERECIVEL"],"precoDeVenda":5.79}"""))
				.andExpect(status().isOk());

		mvc.perform(get("/backend/sku/{id}/edicao", "7891000100103")).andExpect(status().isOk())
				.andExpect(jsonPath("$.sku.descricao").value("Leite Integral 1L Caixa"))
				.andExpect(jsonPath("$.sku.cest").doesNotExist()).andExpect(jsonPath("$.sku.tags[0]").value("PERECIVEL"))
				.andExpect(jsonPath("$.sku.tags.length()").value(1)).andExpect(jsonPath("$.sku.precoDeVenda").value(5.79));

		mvc.perform(post("/backend/sku/{id}/inativar", "7891000100103")).andExpect(status().isOk());
		mvc.perform(get("/backend/sku/pesquisa").param("situacao", "INATIVO")).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value("7891000100103"));
		mvc.perform(post("/backend/sku/{id}/inativar", "7891000100103")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensagem").value("O SKU já está inativo"));

		mvc.perform(post("/backend/sku/{id}/reativar", "7891000100103")).andExpect(status().isOk());
		mvc.perform(get("/backend/sku/{id}/edicao", "7891000100103")).andExpect(jsonPath("$.sku.situacao").value("ATIVO"));
	}

	@Test
	void recusaGtinInvalidoECategoriaInexistente() throws Exception {
		mvc.perform(post("/backend/sku/cadastrar").contentType(MediaType.APPLICATION_JSON)
				.content(LEITE.replace("7891000100103", "7891000100104"))).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensagem").value("O GTIN tem dígito verificador inválido"));

		mvc.perform(post("/backend/sku/cadastrar").contentType(MediaType.APPLICATION_JSON)
				.content(LEITE.replace("7891000100103", "7891000100110").replace("LATICINIOS", "BRINQUEDOS")))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.mensagem").value("Categoria não encontrada"));
	}
}
