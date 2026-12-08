package br.edu.cesar.supermercado.dominio.compartilhado;

/**
 * Barramento de eventos de domínio (padrão Observer): o serviço de domínio posta o evento
 * devolvido pela entidade; a infraestrutura entrega aos observadores.
 */
public interface EventoBarramento {
	void postar(Object evento);
}
