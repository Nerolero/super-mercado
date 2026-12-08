package br.edu.cesar.supermercado.dominio.compartilhado;

import static org.apache.commons.lang3.Validate.notBlank;

import java.util.Objects;

/** Identificador do lote (Rastreabilidade), usado pelos outros contextos para referenciar o lote. */
public class LoteId {
	private final String valor;

	public LoteId(String valor) {
		notBlank(valor, "O id do lote não pode ser vazio");
		this.valor = valor;
	}

	public String getValor() {
		return valor;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof LoteId outro && valor.equals(outro.valor);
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
