package br.edu.cesar.lotetag.domain.estoque;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

public record TarefaRecorrenteId(String valor) {
    public TarefaRecorrenteId {
        exigir(preenchido(valor), "Identificador obrigatório (TarefaRecorrente)");
    }
}
