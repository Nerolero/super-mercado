package br.edu.cesar.lotetag.domain.estoque;

import java.time.LocalDate;

/**
 * Porta usada pelas estratégias de ação: o que elas precisam fazer fora do agregado
 * TarefaRecorrente (bloquear um lote, criar a promoção do lote no contexto Comercial).
 * A implementação fica na camada de aplicação.
 */
public interface ExecutorDeAcoes {
    void bloquearLote(LoteId loteId, String motivo, LocalDate hoje);

    void criarPromocaoDoLote(LoteId loteId, int percentual, LocalDate inicio, String nome);
}
