package br.edu.cesar.supermercado.dominio.compartilhado;

/** Observador de um tipo de evento de domínio (padrão Observer). */
@FunctionalInterface
public interface EventoObservador<E> {
	void observarEvento(E evento);
}
