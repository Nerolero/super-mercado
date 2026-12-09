package br.edu.cesar.supermercado.dominio.catalogo.tag;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import br.edu.cesar.supermercado.dominio.catalogo.CatalogoFuncionalidade;
import br.edu.cesar.supermercado.dominio.catalogo.categoria.Categoria;
import br.edu.cesar.supermercado.dominio.catalogo.categoria.CategoriaId;
import br.edu.cesar.supermercado.dominio.catalogo.sku.Ncm;
import br.edu.cesar.supermercado.dominio.catalogo.sku.UnidadeDeMedida;
import br.edu.cesar.supermercado.dominio.compartilhado.Gtin;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

public class GerenciarTagsFuncionalidade extends CatalogoFuncionalidade {
	private RuntimeException excecao;

	// As tags base vêm da migração V200 (não há comando para criá-las); nos testes, do Contexto
	@Dado("que existem as tags:")
	public void queExistemAsTags(List<Map<String, String>> linhas) {
		for (var linha : linhas) {
			repositorio.salvar(new Tag(new TagId(linha.get("nome")), linha.get("descricao"), simNao(linha.get("base"))));
		}
	}

	@Dado("que o gerente criou a tag {string} com a descrição {string}")
	public void queOGerenteCriouATag(String nome, String descricao) {
		tagServico.criar(nome, descricao);
	}

	@Dado("que o produto com GTIN {string} usa a tag {string}")
	public void queOProdutoUsaATag(String gtin, String tag) {
		repositorio.salvar(new Categoria(new CategoriaId("LATICINIOS"), "Laticínios"));
		skuServico.cadastrar(new Gtin(gtin), "Leite Integral 1L", new Ncm("04011010"), null, UnidadeDeMedida.UN,
				new CategoriaId("LATICINIOS"), List.of(new TagId(tag)), new BigDecimal("5.49"));
	}

	@Quando("o gerente cria a tag {string} com a descrição {string}")
	public void oGerenteCriaATag(String nome, String descricao) {
		executar(() -> tagServico.criar(nome, descricao));
	}

	@Quando("o gerente edita a tag {string} para a descrição {string}")
	public void oGerenteEditaATag(String nome, String descricao) {
		executar(() -> tagServico.editar(new TagId(nome), descricao));
	}

	@Quando("o gerente apaga a tag {string}")
	public void oGerenteApagaATag(String nome) {
		executar(() -> tagServico.apagar(new TagId(nome)));
	}

	@Então("a tag {string} existe com a descrição {string} e base {string}")
	public void aTagExiste(String nome, String descricao, String base) {
		assertTrue(excecao == null, () -> "Operação recusada: " + excecao.getMessage());
		var tag = repositorio.obter(new TagId(nome)).orElseThrow(() -> new AssertionError("Tag não existe: " + nome));
		assertEquals(descricao, tag.getDescricao());
		assertEquals(simNao(base), tag.isBase());
	}

	@Então("a tag {string} não existe")
	public void aTagNaoExiste(String nome) {
		assertTrue(excecao == null, () -> "Operação recusada: " + excecao.getMessage());
		assertTrue(repositorio.obter(new TagId(nome)).isEmpty(), "A tag deveria ter sido apagada");
	}

	@Então("a ação na tag é recusada com a mensagem {string}")
	public void aAcaoNaTagERecusada(String mensagem) {
		assertNotNull(excecao, "A ação deveria ter sido recusada");
		assertEquals(mensagem, excecao.getMessage());
		excecao = null;
	}

	private void executar(Runnable comando) {
		try {
			comando.run();
		} catch (IllegalArgumentException | IllegalStateException | NullPointerException e) {
			excecao = e;
		}
	}

	private static boolean simNao(String celula) {
		return "sim".equals(celula);
	}
}
