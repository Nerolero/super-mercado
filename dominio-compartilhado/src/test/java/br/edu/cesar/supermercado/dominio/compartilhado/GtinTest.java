package br.edu.cesar.supermercado.dominio.compartilhado;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Dígito verificador GS1 em todos os comprimentos aceitos (D75). */
class GtinTest {
	@ParameterizedTest
	@ValueSource(strings = { "96385074", "036000291452", "7891000100103", "7891000100110", "17891000100100" })
	void aceitaGtinComDigitoVerificadorValido(String numero) {
		assertEquals(numero, new Gtin(numero).getNumero());
	}

	@ParameterizedTest
	@ValueSource(strings = { "96385075", "036000291453", "7891000100104", "17891000100101" })
	void recusaDigitoVerificadorInvalido(String numero) {
		var excecao = assertThrows(IllegalArgumentException.class, () -> new Gtin(numero));
		assertEquals("O GTIN tem dígito verificador inválido", excecao.getMessage());
	}

	@Test
	void recusaGtinNulo() {
		assertThrows(NullPointerException.class, () -> new Gtin(null));
	}
}
