package br.edu.cesar.supermercado.dominio.comercial.promocao;

import static org.apache.commons.lang3.Validate.notBlank;

import java.util.Objects;

/** Identificador da Promoção (Comercial, William). Atribuído pelo domínio (UUID), como o do Lote. */
public class PromocaoId {
	private final String valor;

	public PromocaoId(String valor) {
		notBlank(valor, "O id da promoção não pode ser vazio");
		this.valor = valor;
	}

	public String getValor() {
		return valor;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof PromocaoId outro && valor.equals(outro.valor);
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
