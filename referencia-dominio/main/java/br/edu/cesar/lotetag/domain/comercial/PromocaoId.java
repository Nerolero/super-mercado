package br.edu.cesar.lotetag.domain.comercial;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

public record PromocaoId(String valor) {
    public PromocaoId {
        exigir(preenchido(valor), "Identificador obrigatório");
    }
}
