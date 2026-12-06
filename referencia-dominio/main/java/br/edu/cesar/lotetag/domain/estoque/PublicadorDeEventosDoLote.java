package br.edu.cesar.lotetag.domain.estoque;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Padrão Observer (sujeito). O caso de uso, depois de salvar o lote, pede para publicar
 * os eventos que o lote acumulou; cada observador registrado é avisado.
 * Quem muda o lote não conhece quem reage (notificações, promoções, tarefas).
 */
public class PublicadorDeEventosDoLote {
    private final List<ObservadorDeLote> observadores = new CopyOnWriteArrayList<>();

    public void registrar(ObservadorDeLote observador) {
        observadores.add(observador);
    }

    public void remover(ObservadorDeLote observador) {
        observadores.remove(observador);
    }

    public void publicar(Lote lote) {
        for (StatusDoLoteAlterado evento : lote.retirarEventos()) {
            observadores.forEach(o -> o.statusAlterado(evento));
        }
    }
}
