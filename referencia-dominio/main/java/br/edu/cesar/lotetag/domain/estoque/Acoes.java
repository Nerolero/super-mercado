package br.edu.cesar.lotetag.domain.estoque;

import java.time.LocalDate;

/** As quatro estratégias de ação. Uma ação nova entra aqui sem alterar TarefaRecorrente. */
final class Acoes {
    private Acoes() {
    }

    /** Retirar da prateleira e Revisar o lote: o próprio gerente faz; marcar como feita só registra. */
    static final class SomenteRegistro implements EstrategiaDeAcao {
        private final String descricao;

        SomenteRegistro(String descricao) { this.descricao = descricao; }

        @Override
        public String descricaoDaTarefa(TarefaRecorrente origem) { return descricao; }

        @Override
        public void executar(Tarefa tarefa, TarefaRecorrente origem, LocalDate hoje, ExecutorDeAcoes executor) {
        }
    }

    static final class AplicarDesconto implements EstrategiaDeAcao {
        @Override
        public String descricaoDaTarefa(TarefaRecorrente origem) {
            return "Aplicar desconto de " + origem.getPercentualDesconto() + "%";
        }

        @Override
        public void executar(Tarefa tarefa, TarefaRecorrente origem, LocalDate hoje, ExecutorDeAcoes executor) {
            executor.criarPromocaoDoLote(tarefa.getLoteId(), origem.getPercentualDesconto(), hoje, origem.getNome());
        }
    }

    static final class BloquearLote implements EstrategiaDeAcao {
        @Override
        public String descricaoDaTarefa(TarefaRecorrente origem) { return "Bloquear lote"; }

        @Override
        public void executar(Tarefa tarefa, TarefaRecorrente origem, LocalDate hoje, ExecutorDeAcoes executor) {
            executor.bloquearLote(tarefa.getLoteId(), "Tarefa recorrente: " + origem.getNome(), hoje);
        }
    }
}
