package br.edu.cesar.supermercado.dominio.compartilhado;

import static org.apache.commons.lang3.Validate.notBlank;

import java.util.Objects;

/** Identificador da venda (Vendas, dono: Tomás), usado pelos outros contextos para referenciar a venda. */
public class VendaId {
	private final String valor;

	public VendaId(String valor) {
		notBlank(valor, "O id da venda não pode ser vazio");
		this.valor = valor;
	}

	public String getValor() {
		return valor;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof VendaId outro && valor.equals(outro.valor);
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
