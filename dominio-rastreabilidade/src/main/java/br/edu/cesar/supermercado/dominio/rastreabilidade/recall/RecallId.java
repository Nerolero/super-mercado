package br.edu.cesar.supermercado.dominio.rastreabilidade.recall;

import static org.apache.commons.lang3.Validate.notBlank;

import java.util.Objects;

/** Identificador do recall: o número do comunicado da ANVISA ou do fabricante (ex.: RC-2026-0412). */
public class RecallId {
	private final String valor;

	public RecallId(String valor) {
		notBlank(valor, "O número do recall não pode ser vazio");
		this.valor = valor.trim();
	}

	public String getValor() {
		return valor;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof RecallId outro && valor.equals(outro.valor);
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
