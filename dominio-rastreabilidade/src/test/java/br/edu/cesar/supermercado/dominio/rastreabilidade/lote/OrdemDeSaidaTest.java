package br.edu.cesar.supermercado.dominio.rastreabilidade.lote;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;

import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

class OrdemDeSaidaTest {
	@Test
	void iteradorDeOrdemVaziaNaoTemProximoERecusaNext() {
		var iterador = new OrdemDeSaida(new SkuId("SKU-LEITE"), List.of(), LocalDate.of(2026, 11, 18)).iterator();
		assertFalse(iterador.hasNext());
		assertThrows(NoSuchElementException.class, iterador::next);
	}
}
