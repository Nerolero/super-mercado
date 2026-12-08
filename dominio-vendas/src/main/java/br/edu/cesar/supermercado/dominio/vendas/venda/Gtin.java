package br.edu.cesar.supermercado.dominio.vendas.venda;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notBlank;

import java.util.Objects;

/**
 * GTIN lido no PDV (código de barras do SKU: GTIN-8, 12, 13 ou 14). O PDV só confere o formato; o dígito
 * verificador é validado pelo Catálogo (Luís) ao cadastrar o SKU.
 */
public class Gtin {
	private final String valor;

	public Gtin(String valor) {
		notBlank(valor, "O GTIN não pode ser vazio");
		var digitos = valor.trim();
		isTrue(digitos.matches("\\d{8}|\\d{12,14}"), "GTIN inválido");
		this.valor = digitos;
	}

	public String getValor() {
		return valor;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof Gtin outro && valor.equals(outro.valor);
	}

	@Override
	public int hashCode() {
		return Objects.hash(valor);
	}

	@Override
	public String toString() {
		return valor;
	}
}
