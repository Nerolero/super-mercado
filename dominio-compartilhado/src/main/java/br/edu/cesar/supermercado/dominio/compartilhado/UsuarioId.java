package br.edu.cesar.supermercado.dominio.compartilhado;

import static org.apache.commons.lang3.Validate.notBlank;

import java.util.Objects;

/**
 * Identificador do usuário (Acesso, dono: Tomás). Vendas guarda o operador de caixa que abriu a venda
 * por este identificador.
 */
public class UsuarioId {
	private final String valor;

	public UsuarioId(String valor) {
		notBlank(valor, "O id do usuário não pode ser vazio");
		this.valor = valor;
	}

	public String getValor() {
		return valor;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof UsuarioId outro && valor.equals(outro.valor);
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
