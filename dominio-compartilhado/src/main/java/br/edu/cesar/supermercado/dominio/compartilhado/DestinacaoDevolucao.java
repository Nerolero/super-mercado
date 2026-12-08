package br.edu.cesar.supermercado.dominio.compartilhado;

/**
 * Destinação da devolução (Devoluções, dono: Tomás): o que o gerente decide fazer com o item que o cliente
 * devolveu. Fica no Shared Kernel porque viaja no evento {@link DevolucaoDeClienteDestinada}.
 */
public enum DestinacaoDevolucao {
	/** O item está bom: as unidades voltam para o lote de onde saíram. */
	RETORNAR_AO_ESTOQUE,
	/** O item está avariado: não volta para a venda. */
	AVARIA
}
