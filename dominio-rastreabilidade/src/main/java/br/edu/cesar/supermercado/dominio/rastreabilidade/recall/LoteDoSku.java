package br.edu.cesar.supermercado.dominio.rastreabilidade.recall;

import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

import java.time.LocalDate;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;

/** O que o recall precisa saber de um lote: número, validade e quantidade atual na loja. */
public record LoteDoSku(LoteId id, String numero, LocalDate validade, int quantidade) {
	public LoteDoSku {
		notNull(id, "O lote não pode ser nulo");
		notBlank(numero, "O número do lote não pode ser vazio");
		notNull(validade, "A validade não pode ser nula");
	}
}
