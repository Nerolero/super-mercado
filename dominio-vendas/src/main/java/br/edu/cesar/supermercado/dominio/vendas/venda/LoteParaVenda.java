package br.edu.cesar.supermercado.dominio.vendas.venda;

import static org.apache.commons.lang3.Validate.notNull;

import java.time.LocalDate;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;

/**
 * O que o PDV precisa saber de um lote de Rastreabilidade: validade, quantidade e se a situação do lote é
 * ATIVO (lote EM_QUARENTENA, ESGOTADO, VENCIDO, DEVOLVIDO ou DESCARTADO não é ativo).
 */
public record LoteParaVenda(LoteId id, LocalDate validade, int quantidade, boolean ativo) {
	public LoteParaVenda {
		notNull(id, "O lote não pode ser nulo");
		notNull(validade, "A validade não pode ser nula");
	}

	/** Lote vendido no dia: ativo, dentro da validade e com unidades. */
	public boolean vendavelEm(LocalDate hoje) {
		return ativo && !validade.isBefore(hoje) && quantidade > 0;
	}
}
