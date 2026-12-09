package br.edu.cesar.supermercado.dominio.compartilhado;

/**
 * O que foi feito com os lotes ao encerrar o recall (termo da Rastreabilidade, publicado pelo Recall do Tomás em
 * {@link RecallEncerrado}).
 */
public enum DestinoFinal {
	/** Os lotes voltam ao CD por uma Devolução ao CD (contexto Devoluções). */
	DEVOLUCAO_AO_CD,
	/** Os lotes são destruídos na loja. */
	DESTRUICAO
}
