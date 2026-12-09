package br.edu.cesar.supermercado.dominio.catalogo.sku;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notNull;

import java.util.Objects;

/** Código fiscal CEST do SKU: opcional no SKU, mas com 7 dígitos quando existe (INV-SKU-4, D76). */
public class Cest {
	private final String codigo;

	public Cest(String codigo) {
		notNull(codigo, "O CEST não pode ser nulo");
		isTrue(codigo.matches("\\d{7}"), "O CEST deve ter 7 dígitos");
		this.codigo = codigo;
	}

	public String getCodigo() {
		return codigo;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof Cest outro && codigo.equals(outro.codigo);
	}

	@Override
	public int hashCode() {
		return Objects.hash(codigo);
	}

	@Override
	public String toString() {
		return codigo;
	}
}
