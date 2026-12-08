package br.edu.cesar.supermercado.dominio.compartilhado;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class IdentificadoresTest {

	@Test
	void skuIdComMesmoValorEIgual() {
		assertEquals(new SkuId("SKU-1"), new SkuId("SKU-1"));
		assertEquals(new SkuId("SKU-1").hashCode(), new SkuId("SKU-1").hashCode());
		assertNotEquals(new SkuId("SKU-1"), new SkuId("SKU-2"));
	}

	@Test
	void skuIdVazioERejeitado() {
		var excecao = assertThrows(IllegalArgumentException.class, () -> new SkuId(" "));
		assertEquals("O id do SKU não pode ser vazio", excecao.getMessage());
	}

	@Test
	void skuIdNuloERejeitado() {
		var excecao = assertThrows(NullPointerException.class, () -> new SkuId(null));
		assertEquals("O id do SKU não pode ser vazio", excecao.getMessage());
	}

	@Test
	void loteIdComMesmoValorEIgual() {
		assertEquals(new LoteId("L-1"), new LoteId("L-1"));
		assertNotEquals(new LoteId("L-1"), new LoteId("L-2"));
	}

	@Test
	void loteIdVazioERejeitado() {
		var excecao = assertThrows(IllegalArgumentException.class, () -> new LoteId(""));
		assertEquals("O id do lote não pode ser vazio", excecao.getMessage());
	}
}
