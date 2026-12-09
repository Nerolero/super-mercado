package br.edu.cesar.supermercado.dominio.compartilhado;

/** Observador de um tipo de evento de domínio (padrão Observer). */
// Pattern: Observer — observador
@FunctionalInterface
public interface EventoObservador<E> {
	void observarEvento(E evento);
}
