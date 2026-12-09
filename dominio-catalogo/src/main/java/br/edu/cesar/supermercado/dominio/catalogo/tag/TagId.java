package br.edu.cesar.supermercado.dominio.catalogo.tag;

import static org.apache.commons.lang3.Validate.notBlank;

import java.util.Objects;

/** Identificador da Tag (Catálogo). O agregado Tag é do William (Gerenciar Tags); o SKU só guarda o id (D78). */
public class TagId {
	private final String valor;

	public TagId(String valor) {
		notBlank(valor, "O id da tag não pode ser vazio");
		this.valor = valor;
	}

	public String getValor() {
		return valor;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof TagId outro && valor.equals(outro.valor);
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
