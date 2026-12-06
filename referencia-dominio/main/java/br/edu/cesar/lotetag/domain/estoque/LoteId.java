package br.edu.cesar.lotetag.domain.estoque;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

public record LoteId(String valor) {
    public LoteId {
        exigir(preenchido(valor), "Identificador obrigatório (Lote)");
    }
}
