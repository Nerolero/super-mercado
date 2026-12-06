package br.edu.cesar.lotetag.domain.qualidade;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

public record RecallId(String valor) {
    public RecallId {
        exigir(preenchido(valor), "Identificador obrigatório");
    }
}
