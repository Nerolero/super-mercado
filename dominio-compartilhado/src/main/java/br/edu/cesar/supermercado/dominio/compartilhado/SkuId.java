package br.edu.cesar.supermercado.dominio.compartilhado;

import static org.apache.commons.lang3.Validate.notBlank;

import java.util.Objects;

/** Identificador do SKU (Catálogo), usado pelos outros contextos para referenciar o SKU. */
public class SkuId {
	private final String valor;

	public SkuId(String valor) {
		notBlank(valor, "O id do SKU não pode ser vazio");
		this.valor = valor;
	}

	public String getValor() {
		return valor;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof SkuId outro && valor.equals(outro.valor);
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
