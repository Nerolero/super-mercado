package br.edu.cesar.supermercado.dominio.vendas.venda;

/** Situação da venda. Só avança: ABERTA → CONCLUIDA ou ABERTA → CANCELADA (venda concluída não é cancelada). */
public enum SituacaoVenda {
	ABERTA, CONCLUIDA, CANCELADA
}
