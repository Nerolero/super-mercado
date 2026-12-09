package br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd;

/** Situação da Devolução ao CD. Só avança: ABERTA → ENVIADA_AO_CD → CONCLUIDA. */
public enum SituacaoDevolucaoAoCd {
	ABERTA, ENVIADA_AO_CD, CONCLUIDA
}
