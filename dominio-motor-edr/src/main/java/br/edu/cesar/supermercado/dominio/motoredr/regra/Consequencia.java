package br.edu.cesar.supermercado.dominio.motoredr.regra;

import java.time.LocalDateTime;

/**
 * Ação disparada quando a regra é atendida. Uma implementação por {@link TipoConsequencia}; o Motor escolhe a
 * estratégia pelo tipo guardado na regra e não conhece o que cada uma faz.
 */
// Pattern: Strategy — estratégia
public interface Consequencia {
	TipoConsequencia getTipo();

	/** O que a consequência faria, sem executar (teste da regra e histórico). */
	String descrever(RegraEdr regra, Fato fato);

	void executar(RegraEdr regra, Fato fato, LocalDateTime agora);
}
