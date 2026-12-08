package br.edu.cesar.supermercado.dominio.compartilhado;

/**
 * Barramento de eventos de domínio (padrão Observer): o serviço de domínio posta o evento
 * devolvido pela entidade; os observadores se registram com
 * {@code adicionar(this::tratarX)} e recebem os eventos postados.
 */
public interface EventoBarramento {
	<E> void adicionar(EventoObservador<E> observador);

	void postar(Object evento);
}
