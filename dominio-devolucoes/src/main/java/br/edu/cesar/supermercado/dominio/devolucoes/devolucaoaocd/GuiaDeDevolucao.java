package br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd;

import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

import java.time.LocalDate;
import java.util.Objects;

/** Guia de Devolução: documento que formaliza e rastreia a Devolução ao CD. Gerada no envio. */
public class GuiaDeDevolucao {
	private final String numero;
	private final LocalDate data;

	public GuiaDeDevolucao(String numero, LocalDate data) {
		notBlank(numero, "O número da guia não pode ser vazio");
		notNull(data, "A data da guia não pode ser nula");
		this.numero = numero;
		this.data = data;
	}

	public String getNumero() {
		return numero;
	}

	public LocalDate getData() {
		return data;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof GuiaDeDevolucao outra && numero.equals(outra.numero) && data.equals(outra.data);
	}

	@Override
	public int hashCode() {
		return Objects.hash(numero, data);
	}

	@Override
	public String toString() {
		return numero;
	}
}
