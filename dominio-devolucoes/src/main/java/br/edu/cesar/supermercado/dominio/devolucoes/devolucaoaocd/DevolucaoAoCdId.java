package br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd;

import static org.apache.commons.lang3.Validate.notBlank;

import java.util.Objects;

public class DevolucaoAoCdId {
	private final String valor;

	public DevolucaoAoCdId(String valor) {
		notBlank(valor, "O id da devolução ao CD não pode ser vazio");
		this.valor = valor;
	}

	public String getValor() {
		return valor;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof DevolucaoAoCdId outro && valor.equals(outro.valor);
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
