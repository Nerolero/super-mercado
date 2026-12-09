package br.edu.cesar.supermercado.dominio.catalogo.sku;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import br.edu.cesar.supermercado.dominio.catalogo.CatalogoFuncionalidade;
import br.edu.cesar.supermercado.dominio.catalogo.categoria.Categoria;
import br.edu.cesar.supermercado.dominio.catalogo.categoria.CategoriaId;
import br.edu.cesar.supermercado.dominio.catalogo.tag.TagId;
import br.edu.cesar.supermercado.dominio.compartilhado.Gtin;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

public class GerenciarProdutosFuncionalidade extends CatalogoFuncionalidade {
	private RuntimeException excecao;

	@Dado("que existem as categorias:")
	public void queExistemAsCategorias(List<Map<String, String>> linhas) {
		for (var linha : linhas) {
			repositorio.salvar(new Categoria(new CategoriaId(linha.get("id")), linha.get("nome")));
		}
	}

	@Dado("que existe o SKU com GTIN {string}, descrição {string}, categoria {string}, tags {string} e preço {bigdecimal}")
	public void queExisteOSku(String gtin, String descricao, String categoria, String tags, BigDecimal preco) {
		skuServico.cadastrar(new Gtin(gtin), descricao, new Ncm("04032000"), null, UnidadeDeMedida.UN,
				new CategoriaId(categoria), tags(tags), preco);
	}

	@Dado("que o SKU com GTIN {string} está inativo")
	public void queOSkuEstaInativo(String gtin) {
		skuServico.inativar(new SkuId(gtin));
	}

	@Quando("o gerente cadastra o SKU:")
	public void oGerenteCadastraOSku(List<Map<String, String>> linhas) {
		var linha = linhas.get(0);
		executar(() -> skuServico.cadastrar(new Gtin(texto(linha.get("gtin"))), texto(linha.get("descricao")),
				new Ncm(texto(linha.get("ncm"))), cest(linha.get("cest")), UnidadeDeMedida.valueOf(linha.get("unidade")),
				new CategoriaId(linha.get("categoria")), tags(linha.get("tags")), new BigDecimal(linha.get("preco"))));
	}

	@Quando("o gerente edita o SKU com GTIN {string}:")
	public void oGerenteEditaOSku(String gtin, List<Map<String, String>> linhas) {
		var linha = linhas.get(0);
		executar(() -> skuServico.editar(new SkuId(gtin), texto(linha.get("descricao")), new Ncm(texto(linha.get("ncm"))),
				cest(linha.get("cest")), UnidadeDeMedida.valueOf(linha.get("unidade")),
				new CategoriaId(linha.get("categoria")), tags(linha.get("tags")), new BigDecimal(linha.get("preco"))));
	}

	@Quando("o gerente inativa o SKU com GTIN {string}")
	public void oGerenteInativaOSku(String gtin) {
		executar(() -> skuServico.inativar(new SkuId(gtin)));
	}

	@Quando("o gerente reativa o SKU com GTIN {string}")
	public void oGerenteReativaOSku(String gtin) {
		executar(() -> skuServico.reativar(new SkuId(gtin)));
	}

	@Então("o SKU com GTIN {string} fica cadastrado com:")
	public void oSkuFicaCadastradoCom(String gtin, List<Map<String, String>> linhas) {
		var linha = linhas.get(0);
		var sku = sku(gtin);
		assertEquals(linha.get("descricao"), sku.getDescricao());
		assertEquals(linha.get("ncm"), sku.getNcm().getCodigo());
		var cest = cest(linha.get("cest"));
		if (cest == null) {
			assertNull(sku.getCest());
		} else {
			assertEquals(cest, sku.getCest());
		}
		assertEquals(UnidadeDeMedida.valueOf(linha.get("unidade")), sku.getUnidadeDeMedida());
		assertEquals(new CategoriaId(linha.get("categoria")), sku.getCategoria());
		assertEquals(tags(linha.get("tags")), sku.getTags());
		assertEquals(0, new BigDecimal(linha.get("preco")).compareTo(sku.getPrecoDeVenda()));
		assertEquals(SituacaoSku.valueOf(linha.get("situacao")), sku.getSituacao());
	}

	@Então("o SKU com GTIN {string} tem situação {string}")
	public void oSkuTemSituacao(String gtin, String situacao) {
		assertEquals(SituacaoSku.valueOf(situacao), sku(gtin).getSituacao());
	}

	@Então("a operação é recusada com a mensagem {string}")
	public void aOperacaoERecusada(String mensagem) {
		assertNotNull(excecao, "A operação deveria ter sido recusada");
		assertEquals(mensagem, excecao.getMessage());
	}

	private void executar(Runnable comando) {
		try {
			comando.run();
		} catch (IllegalArgumentException | IllegalStateException | NullPointerException e) {
			excecao = e;
		}
	}

	private Sku sku(String gtin) {
		assertNull(excecao, () -> "Operação recusada: " + excecao.getMessage());
		return repositorio.obter(new SkuId(gtin)).orElseThrow(() -> new AssertionError("SKU não cadastrado: " + gtin));
	}

	// Célula vazia do Gherkin chega como null: a descrição vazia é ""
	private static String texto(String celula) {
		return celula == null ? "" : celula;
	}

	private static Cest cest(String celula) {
		return celula == null || celula.isBlank() ? null : new Cest(celula);
	}

	private static List<TagId> tags(String celula) {
		if (celula == null || celula.isBlank()) {
			return List.of();
		}
		return Arrays.stream(celula.split(",")).map(String::trim).map(TagId::new).toList();
	}
}
