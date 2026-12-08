package br.edu.cesar.supermercado.dominio.rastreabilidade.lote;

/** Situação do lote (D37). ATIVO, VENCIDO e ESGOTADO são calculados pelo {@link Lote}; os demais chegam com Recall e Inventário. */
public enum SituacaoLote {
	ATIVO, EM_QUARENTENA, ESGOTADO, VENCIDO, DEVOLVIDO, DESCARTADO
}
