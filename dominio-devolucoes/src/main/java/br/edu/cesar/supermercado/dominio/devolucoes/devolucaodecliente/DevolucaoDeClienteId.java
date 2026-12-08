package br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente;

import static org.apache.commons.lang3.Validate.notBlank;

import java.util.Objects;

public class DevolucaoDeClienteId {
	private final String valor;

	public DevolucaoDeClienteId(String valor) {
		notBlank(valor, "O id da devolução não pode ser vazio");
		this.valor = valor;
	}

	public String getValor() {
		return valor;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof DevolucaoDeClienteId outro && valor.equals(outro.valor);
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
