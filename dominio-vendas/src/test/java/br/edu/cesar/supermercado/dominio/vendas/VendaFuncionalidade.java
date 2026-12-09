package br.edu.cesar.supermercado.dominio.vendas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import br.edu.cesar.supermercado.dominio.compartilhado.EventoBarramento;
import br.edu.cesar.supermercado.dominio.compartilhado.EventoObservador;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SellOutRegistrado;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.compartilhado.UsuarioId;
import br.edu.cesar.supermercado.dominio.compartilhado.VendaId;
import br.edu.cesar.supermercado.dominio.vendas.venda.FormaPagamento;
import br.edu.cesar.supermercado.dominio.compartilhado.Gtin;
import br.edu.cesar.supermercado.dominio.vendas.venda.LoteParaVenda;
import br.edu.cesar.supermercado.dominio.vendas.venda.SituacaoVenda;
import br.edu.cesar.supermercado.dominio.vendas.venda.SkuParaVenda;
import br.edu.cesar.supermercado.dominio.vendas.venda.Venda;
import br.edu.cesar.supermercado.dominio.vendas.venda.VendaServico;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

/** Passos da funcionalidade PDV Frente de Caixa. O barramento de eventos guarda o que foi publicado. */
public class VendaFuncionalidade implements EventoBarramento {
	private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	private final Repositorio repositorio = new Repositorio();
	private final List<Object> eventos = new ArrayList<>();
	private final VendaServico servico = new VendaServico(repositorio, repositorio, repositorio, repositorio, this);

	private LocalDateTime agora;
	private VendaId vendaId;
	private RuntimeException excecao;
	private BigDecimal precoInformado;

	@Override
	public <E> void adicionar(EventoObservador<E> observador) {
	}

	@Override
	public void postar(Object evento) {
		eventos.add(evento);
	}

	@Dado("^que agora é (\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2})$")
	public void queAgoraE(String dataHora) {
		agora = LocalDateTime.parse(dataHora, DATA_HORA);
	}

	@Dado("que o catálogo tem os SKUs:")
	public void queOCatalogoTemOsSkus(List<Map<String, String>> linhas) {
		for (var linha : linhas) {
			var sku = new SkuParaVenda(new SkuId(linha.get("SKU")), linha.get("descrição"),
					"ATIVO".equals(linha.get("situação")));
			repositorio.skus.put(new Gtin(linha.get("GTIN")), sku);
		}
	}

	@Dado("que Rastreabilidade tem os lotes, na ordem de saída:")
	public void queRastreabilidadeTemOsLotes(List<Map<String, String>> linhas) {
		for (var linha : linhas) {
			var lote = new LoteParaVenda(new LoteId(linha.get("lote")), LocalDate.parse(linha.get("validade"), DATA),
					Integer.parseInt(linha.get("quantidade")), "ATIVO".equals(linha.get("situação")));
			repositorio.lotes.add(new Repositorio.LoteDoSku(new SkuId(linha.get("SKU")), lote));
		}
	}

	@Dado("que o Comercial informa os preços finais:")
	public void queOComercialInformaOsPrecosFinais(List<Map<String, String>> linhas) {
		for (var linha : linhas) {
			repositorio.precos.put(new LoteId(linha.get("lote")), dinheiro(linha.get("preço final")));
		}
	}

	@Dado("que o operador de caixa {string} abriu a venda {string}")
	public void queOOperadorAbriuAVenda(String operador, String venda) {
		vendaId = new VendaId(venda);
		servico.abrir(vendaId, new UsuarioId(operador), agora);
	}

	@Dado("que o lote {string} tem validade {string}, quantidade {int} e situação {string}")
	public void queOLoteTem(String lote, String validade, int quantidade, String situacao) {
		repositorio.alterarLote(new LoteId(lote), LocalDate.parse(validade, DATA), quantidade,
				"ATIVO".equals(situacao));
	}

	@Dado("que o caixa leu o GTIN {string} com quantidade {int}")
	public void queOCaixaLeuOGtin(String gtin, int quantidade) {
		servico.adicionarItem(vendaId, new Gtin(gtin), quantidade, agora);
	}

	@Dado("que o caixa fechou a venda com {string}")
	public void queOCaixaFechouAVenda(String forma) {
		servico.fechar(vendaId, FormaPagamento.valueOf(forma), agora);
	}

	@Quando("o caixa lê o GTIN {string} com quantidade {int}")
	public void oCaixaLeOGtin(String gtin, int quantidade) {
		tentar(() -> servico.adicionarItem(vendaId, new Gtin(gtin), quantidade, agora));
	}

	@Quando("o caixa cancela o item {int}")
	public void oCaixaCancelaOItem(int numero) {
		tentar(() -> servico.cancelarItem(vendaId, numero - 1));
	}

	@Quando("o caixa fecha a venda com {string}")
	public void oCaixaFechaAVenda(String forma) {
		tentar(() -> servico.fechar(vendaId, FormaPagamento.valueOf(forma), agora));
	}

	@Quando("o caixa fecha a venda sem forma de pagamento")
	public void oCaixaFechaAVendaSemFormaDePagamento() {
		tentar(() -> servico.fechar(vendaId, null, agora));
	}

	@Quando("o caixa consulta o preço do GTIN {string}")
	public void oCaixaConsultaOPreco(String gtin) {
		tentar(() -> precoInformado = servico.consultarPreco(new Gtin(gtin), agora));
	}

	@Então("a venda tem os itens:")
	public void aVendaTemOsItens(List<Map<String, String>> esperados) {
		var itens = venda().getItens();
		assertEquals(esperados.size(), itens.size());
		for (int i = 0; i < esperados.size(); i++) {
			var esperado = esperados.get(i);
			var item = itens.get(i);
			assertEquals(esperado.get("descrição"), item.getDescricao());
			assertEquals(new LoteId(esperado.get("lote")), item.getLote());
			assertEquals(Integer.parseInt(esperado.get("quantidade")), item.getQuantidade());
			assertEquals(dinheiro(esperado.get("preço final")), item.getPrecoFinal());
		}
	}

	@Então("^o total da venda é (R\\$ [\\d.,]+)$")
	public void oTotalDaVendaE(String total) {
		assertEquals(dinheiro(total), venda().getTotal());
	}

	@Então("a operação é recusada com a mensagem {string}")
	public void aOperacaoERecusada(String mensagem) {
		assertNotNull(excecao, "A operação deveria ter sido recusada");
		assertEquals(mensagem, excecao.getMessage());
	}

	@Então("a venda fica sem itens")
	public void aVendaFicaSemItens() {
		assertTrue(venda().getItens().isEmpty());
	}

	@Então("nenhum sell-out é publicado")
	public void nenhumSellOutEPublicado() {
		assertTrue(eventos.stream().noneMatch(SellOutRegistrado.class::isInstance));
	}

	@Então("a venda {string} fica {string} com forma de pagamento {string}")
	public void aVendaFica(String venda, String situacao, String forma) {
		var encontrada = repositorio.obter(new VendaId(venda)).orElseThrow();
		assertEquals(SituacaoVenda.valueOf(situacao), encontrada.getSituacao());
		assertEquals(FormaPagamento.valueOf(forma), encontrada.getFormaPagamento());
	}

	@Então("^o cupom da venda é emitido em (\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2})$")
	public void oCupomEEmitido(String dataHora) {
		var cupom = venda().getCupom();
		assertNotNull(cupom);
		assertEquals(vendaId, cupom.getVenda());
		assertEquals(LocalDateTime.parse(dataHora, DATA_HORA), cupom.getEmitidoEm());
	}

	@Então("é publicado o sell-out da venda {string} com os itens:")
	public void ePublicadoOSellOut(String venda, List<Map<String, String>> esperados) {
		var sellOuts = eventos.stream().filter(SellOutRegistrado.class::isInstance).map(SellOutRegistrado.class::cast)
				.toList();
		assertEquals(1, sellOuts.size());
		var evento = sellOuts.get(0);
		assertEquals(new VendaId(venda), evento.getVenda());
		assertEquals(agora, evento.getOcorreuEm());
		var itens = esperados.stream().map(linha -> new SellOutRegistrado.Item(new SkuId(linha.get("SKU")),
				new LoteId(linha.get("lote")), Integer.parseInt(linha.get("quantidade")))).toList();
		assertEquals(itens, evento.getItens());
	}

	@Então("^o preço informado é (R\\$ [\\d.,]+)$")
	public void oPrecoInformadoE(String preco) {
		assertEquals(dinheiro(preco), precoInformado);
	}

	private Venda venda() {
		return repositorio.obter(vendaId).orElseThrow();
	}

	private void tentar(Runnable acao) {
		try {
			acao.run();
		} catch (IllegalArgumentException | IllegalStateException | NullPointerException e) {
			excecao = e;
		}
	}

	private static BigDecimal dinheiro(String texto) {
		var formato = (DecimalFormat) NumberFormat.getNumberInstance(Locale.forLanguageTag("pt-BR"));
		formato.setParseBigDecimal(true);
		try {
			return ((BigDecimal) formato.parse(texto.replace("R$", "").trim())).setScale(2, RoundingMode.HALF_EVEN);
		} catch (ParseException e) {
			throw new IllegalArgumentException("Valor inválido: " + texto, e);
		}
	}
}
