package br.edu.cesar.supermercado.dominio.rastreabilidade.recall;

/**
 * Etapa do recall. Só avança: EM_QUARENTENA (registrado, lotes em quarentena, tarefas abertas) → RECOLHENDO
 * (primeiro recolhimento registrado) → ENCERRADO (tudo recolhido e destino final escolhido).
 */
public enum EtapaRecall {
	EM_QUARENTENA, RECOLHENDO, ENCERRADO
}
