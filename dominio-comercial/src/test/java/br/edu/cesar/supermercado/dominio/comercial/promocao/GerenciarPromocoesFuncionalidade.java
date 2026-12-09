package br.edu.cesar.supermercado.dominio.comercial.promocao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import br.edu.cesar.supermercado.dominio.comercial.Repositorio;
import br.edu.cesar.supermercado.dominio.comercial.preco.Preco;
import br.edu.cesar.supermercado.dominio.comercial.preco.PrecoServico;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import io.cucumber.java.ParameterType;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

public class GerenciarPromocoesFuncionalidade {
	private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private final Repositorio repositorio = new Repositorio();
	private final PromocaoServico promocaoServico = new PromocaoServico(repositorio);
	private final PrecoServico precoServico = new PrecoServico(repositorio, repositorio);
	private RuntimeException excecao;
	private Preco preco;

	// Os valores do .feature usam ponto decimal (5.49, 50.01); o {bigdecimal} do Cucumber segue o
	// idioma do arquivo (pt), onde o ponto é separador de milhar e 5.49 viraria 549.
	@ParameterType("-?\\d+(?:\\.\\d+)?")
	public BigDecimal decimal(String valor) {
		return new BigDecimal(valor);
	}

	@Dado("que o SKU {string} tem preço de venda {decimal}")
	public void queOSkuTemPrecoDeVenda(String sku, BigDecimal preco) {
		repositorio.definirPrecoDeVenda(new SkuId(sku), preco);
	}

	// Os lotes são do Luís: a promoção só guarda o LoteId (o número do lote serve de id nos testes)
	@Dado("que o SKU {string} tem os lotes {string} e {string}")
	public void queOSkuTemOsLotes(String sku, String lote1, String lote2) {
	}

	@Dado("que existe a promoção {string} para o SKU {string} com {decimal}% de {word} a {word}")
	@Quando("o gerente cria a promoção {string} para o SKU {string} com {decimal}% de {word} a {word}")
	public void criarParaSku(String nome, String sku, BigDecimal desconto, String inicio, String fim) {
		executar(() -> promocaoServico.criar(nome, AlvoPromocao.SKU, new SkuId(sku), null, desconto, data(inicio),
				data(fim)));
	}

	@Dado("que existe a promoção {string} para o lote {string} do SKU {string} com {decimal}% de {word} a {word}")
	@Quando("o gerente cria a promoção {string} para o lote {string} do SKU {string} com {decimal}% de {word} a {word}")
	public void criarParaLote(String nome, String lote, String sku, BigDecimal desconto, String inicio, String fim) {
		executar(() -> promocaoServico.criar(nome, AlvoPromocao.LOTE, new SkuId(sku), new LoteId(lote), desconto,
				data(inicio), data(fim)));
	}

	@Dado("que a promoção {string} foi encerrada")
	@Quando("o gerente encerra a promoção {string}")
	public void encerrar(String nome) {
		executar(() -> promocaoServico.encerrar(promocao(nome).getId()));
	}

	@Quando("o gerente edita a promoção {string} para {decimal}% de {word} a {word}")
	public void editar(String nome, BigDecimal desconto, String inicio, String fim) {
		executar(() -> promocaoServico.editar(promocao(nome).getId(), nome, desconto, data(inicio), data(fim)));
	}

	@Quando("o PDV consulta o preço final do SKU {string} do lote {string} em {word}")
	public void consultarPrecoFinal(String sku, String lote, String dia) {
		preco = precoServico.precoFinal(new SkuId(sku), new LoteId(lote), data(dia));
	}

	@Então("a promoção {string} fica {string} com {decimal}% de {word} a {word}")
	public void aPromocaoFica(String nome, String situacao, BigDecimal desconto, String inicio, String fim) {
		assertTrue(excecao == null, () -> "Operação recusada: " + excecao.getMessage());
		var promocao = promocao(nome);
		assertEquals(SituacaoPromocao.valueOf(situacao), promocao.getSituacao());
		assertEquals(0, desconto.compareTo(promocao.getPercentual()));
		assertEquals(data(inicio), promocao.getInicio());
		assertEquals(data(fim), promocao.getFim());
	}

	@Então("a ação na promoção é recusada com a mensagem {string}")
	public void aAcaoERecusada(String mensagem) {
		assertNotNull(excecao, "A ação deveria ter sido recusada");
		assertEquals(mensagem, excecao.getMessage());
		excecao = null;
	}

	@Então("o preço final é {decimal}")
	public void oPrecoFinalE(BigDecimal esperado) {
		assertEquals(0, esperado.compareTo(preco.getValor()), () -> "Preço final: " + preco.getDescricao());
	}

	private Promocao promocao(String nome) {
		return repositorio.obterPorNome(nome).orElseThrow(() -> new AssertionError("Promoção não existe: " + nome));
	}

	private void executar(Runnable comando) {
		try {
			comando.run();
		} catch (IllegalArgumentException | IllegalStateException | NullPointerException e) {
			excecao = e;
		}
	}

	private static LocalDate data(String texto) {
		return LocalDate.parse(texto, DATA);
	}
}
