package br.edu.cesar.supermercado.dominio.catalogo.sku;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notNull;

import java.util.Objects;

/** Código fiscal NCM do SKU: obrigatório, 8 dígitos (INV-SKU-4, D76). */
public class Ncm {
	private final String codigo;

	public Ncm(String codigo) {
		notNull(codigo, "O NCM não pode ser nulo");
		isTrue(codigo.matches("\\d{8}"), "O NCM deve ter 8 dígitos");
		this.codigo = codigo;
	}

	public String getCodigo() {
		return codigo;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof Ncm outro && codigo.equals(outro.codigo);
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
