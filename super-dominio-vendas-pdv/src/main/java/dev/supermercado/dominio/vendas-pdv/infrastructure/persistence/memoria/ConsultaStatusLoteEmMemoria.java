package dev.supermercado.dominio.vendas_pdv.infrastructure.persistence.memoria;

import dev.supermercado.dominio.vendas_pdv.domain.port.ConsultaStatusLote;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Implementação em memória da porta ConsultaStatusLote.
 * Permite simular lotes em quarentena, bloqueados ou em recall para testes,
 * enquanto o contexto Rastreabilidade não está pronto.
 */
public class ConsultaStatusLoteEmMemoria implements ConsultaStatusLote {

    private final Set<String> lotesQuarentena = new java.util.HashSet<>();
    private final Set<String> lotesBloqueados = new java.util.HashSet<>();
    private final Set<String> lotesRecall = new java.util.HashSet<>();

    @Override
    public boolean estaEmQuarentena(String loteId) {
        return lotesQuarentena.contains(loteId);
    }

    @Override
    public boolean estaBloqueado(String loteId) {
        return lotesBloqueados.contains(loteId);
    }

    @Override
    public boolean estaEmRecall(String loteId) {
        return lotesRecall.contains(loteId);
    }

    public void colocarEmQuarentena(String loteId) {
        lotesQuarentena.add(loteId);
    }

    public void retirarDaQuarentena(String loteId) {
        lotesQuarentena.remove(loteId);
    }

    public void bloquear(String loteId) {
        lotesBloqueados.add(loteId);
    }

    public void desbloquear(String loteId) {
        lotesBloqueados.remove(loteId);
    }

    public void colocarEmRecall(String loteId) {
        lotesRecall.add(loteId);
    }

    public void retirarDoRecall(String loteId) {
        lotesRecall.remove(loteId);
    }

    public boolean lotesEmQuarentenaVazios() {
        return lotesQuarentena.isEmpty();
    }
}
