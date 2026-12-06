package br.edu.cesar.lotetag.domain.estoque;

import java.time.LocalDate;

/** Padrão Strategy: cada ação de tarefa recorrente é uma estratégia executada quando a tarefa é feita. */
public interface EstrategiaDeAcao {
    String descricaoDaTarefa(TarefaRecorrente origem);

    void executar(Tarefa tarefa, TarefaRecorrente origem, LocalDate hoje, ExecutorDeAcoes executor);
}
