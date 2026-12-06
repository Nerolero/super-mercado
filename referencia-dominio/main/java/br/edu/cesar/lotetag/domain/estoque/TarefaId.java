package br.edu.cesar.lotetag.domain.estoque;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

public record TarefaId(String valor) {
    public TarefaId {
        exigir(preenchido(valor), "Identificador obrigatório (Tarefa)");
    }
}
