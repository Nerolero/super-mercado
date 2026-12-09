package br.edu.cesar.supermercado.dominio.compartilhado;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notNull;

import java.util.Objects;

/** Código de barras do SKU (GTIN-8/12/13/14) com dígito verificador GS1 (INV-SKU-2, D75). */
public class Gtin {
	private final String numero;

	public Gtin(String numero) {
		notNull(numero, "O GTIN não pode ser nulo");
		isTrue(numero.matches("\\d{8}|\\d{12,14}"), "O GTIN deve ter 8, 12, 13 ou 14 dígitos");
		isTrue(digitoVerificadorValido(numero), "O GTIN tem dígito verificador inválido");
		this.numero = numero;
	}

	// Regra pública GS1: da direita para a esquerda, sem o último dígito, pesos 3, 1, 3, 1...;
	// o dígito verificador completa a soma até o próximo múltiplo de 10.
	private static boolean digitoVerificadorValido(String numero) {
		var soma = 0;
		var peso = 3;
		for (var i = numero.length() - 2; i >= 0; i--) {
			soma += (numero.charAt(i) - '0') * peso;
			peso = 4 - peso;
		}
		var digito = (10 - soma % 10) % 10;
		return digito == numero.charAt(numero.length() - 1) - '0';
	}

	public String getNumero() {
		return numero;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof Gtin outro && numero.equals(outro.numero);
	}

	@Override
	public int hashCode() {
		return Objects.hash(numero);
	}

	@Override
	public String toString() {
		return numero;
	}
}
