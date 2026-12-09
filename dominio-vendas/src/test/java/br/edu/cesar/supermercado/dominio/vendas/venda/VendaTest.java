package br.edu.cesar.supermercado.dominio.vendas.venda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.compartilhado.UsuarioId;
import br.edu.cesar.supermercado.dominio.compartilhado.VendaId;

class VendaTest {
	private static final LocalDateTime ABERTURA = LocalDateTime.of(2026, 11, 18, 10, 30);
	private static final LoteId LEITE_045 = new LoteId("L2311-045");

	private Venda novaVenda() {
		return new Venda(new VendaId("V-0001"), new UsuarioId("U-0002"), ABERTURA);
	}

	private ItemVenda leite(int quantidade) {
		return new ItemVenda(new SkuId("SKU-0001"), LEITE_045, "Leite Integral 1L", quantidade, new BigDecimal("3.84"));
	}

	@Test
	void vendaNovaFicaAbertaSemItensESemCupom() {
		var venda = novaVenda();
		assertEquals(SituacaoVenda.ABERTA, venda.getSituacao());
		assertEquals(List.of(), venda.getItens());
		assertNull(venda.getCupom());
		assertEquals(new BigDecimal("0.00"), venda.getTotal());
	}

	@Test
	void totalSomaOsSubtotaisDosItens() {
		var venda = novaVenda();
		venda.adicionarItem(leite(2));
		venda.adicionarItem(new ItemVenda(new SkuId("SKU-0003"), new LoteId("L2310-112"),
				"Peito de Frango Congelado 1kg", 1, new BigDecimal("21.90")));
		assertEquals(new BigDecimal("29.58"), venda.getTotal());
	}

	@Test
	void quantidadeDoLoteSomaSoOsItensDoLote() {
		var venda = novaVenda();
		venda.adicionarItem(leite(2));
		venda.adicionarItem(leite(3));
		assertEquals(5, venda.quantidadeDoLote(LEITE_045));
		assertEquals(0, venda.quantidadeDoLote(new LoteId("L2311-060")));
	}

	@Test
	void cancelarItemInexistenteERecusado() {
		var venda = novaVenda();
		var excecao = assertThrows(IllegalArgumentException.class, () -> venda.cancelarItem(0));
		assertEquals("Item não encontrado na venda", excecao.getMessage());
	}

	@Test
	void vendaCanceladaNaoRecebeItens() {
		var venda = novaVenda();
		venda.cancelar();
		var excecao = assertThrows(IllegalStateException.class, () -> venda.adicionarItem(leite(1)));
		assertEquals("A venda não está aberta", excecao.getMessage());
	}

	@Test
	void vendaConcluidaNaoECancelada() {
		var venda = novaVenda();
		venda.adicionarItem(leite(1));
		venda.fechar(FormaPagamento.DINHEIRO, ABERTURA.plusMinutes(3));
		var excecao = assertThrows(IllegalStateException.class, venda::cancelar);
		assertEquals("A venda não está aberta", excecao.getMessage());
	}

	@Test
	void vendaConcluidaSemCupomNaoEReconstruida() {
		var excecao = assertThrows(IllegalArgumentException.class,
				() -> new Venda(new VendaId("V-0001"), new UsuarioId("U-0002"), ABERTURA, SituacaoVenda.CONCLUIDA,
						List.of(leite(1)), FormaPagamento.PIX, null));
		assertEquals("Venda concluída precisa de itens, forma de pagamento e cupom", excecao.getMessage());
	}

	@Test
	void itemComPrecoFinalZeroERecusado() {
		var excecao = assertThrows(IllegalArgumentException.class, () -> new ItemVenda(new SkuId("SKU-0001"),
				LEITE_045, "Leite Integral 1L", 1, BigDecimal.ZERO));
		assertEquals("O preço final deve ser maior que zero", excecao.getMessage());
	}

	@Test
	void gtinComLetrasERecusado() {
		var excecao = assertThrows(IllegalArgumentException.class, () -> new Gtin("78910001A0103"));
		assertEquals("GTIN inválido", excecao.getMessage());
	}

	@Test
	void gtinAceitaOsTamanhosDoPadrao() {
		assertEquals("12345670", new Gtin("12345670").getValor());
		assertEquals("7891000100103", new Gtin(" 7891000100103 ").getValor());
		assertEquals("17891000100100", new Gtin("17891000100100").getValor());
	}
}
