package br.edu.cesar.supermercado.infraestrutura.evento;

import static org.apache.commons.lang3.Validate.notNull;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationListener;
import org.springframework.context.PayloadApplicationEvent;
import org.springframework.context.event.ApplicationEventMulticaster;
import org.springframework.stereotype.Component;

import br.edu.cesar.supermercado.dominio.compartilhado.EventoBarramento;
import br.edu.cesar.supermercado.dominio.compartilhado.EventoObservador;

/**
 * Barramento de eventos de domínio sobre os eventos do Spring (padrão Observer), igual ao exemplo do professor
 * (sgb-2025-01). Uma única implementação para o projeto todo: os outros contextos usam esta mesma.
 */
@Component
public class EventoBarramentoImpl implements EventoBarramento {
	@Autowired
	private ApplicationEventMulticaster multicaster;

	@Autowired
	private ApplicationEventPublisher publicador;

	@Override
	public <E> void adicionar(EventoObservador<E> observador) {
		notNull(observador, "O observador não pode ser nulo");
		multicaster.addApplicationListener(new ApplicationListener<PayloadApplicationEvent<E>>() {
			@Override
			public void onApplicationEvent(PayloadApplicationEvent<E> evento) {
				observador.observarEvento(evento.getPayload());
			}
		});
	}

	@Override
	public void postar(Object evento) {
		notNull(evento, "O evento não pode ser nulo");
		publicador.publishEvent(evento);
	}
}
