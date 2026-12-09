package br.edu.cesar.supermercado.dominio.catalogo.categoria;

import static org.apache.commons.lang3.Validate.notBlank;

import java.util.Objects;

/** Identificador da Categoria (lista fixa, D79). */
public class CategoriaId {
	private final String valor;

	public CategoriaId(String valor) {
		notBlank(valor, "O id da categoria não pode ser vazio");
		this.valor = valor;
	}

	public String getValor() {
		return valor;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof CategoriaId outro && valor.equals(outro.valor);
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
