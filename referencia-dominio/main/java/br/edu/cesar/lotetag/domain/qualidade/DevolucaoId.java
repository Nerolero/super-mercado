package br.edu.cesar.lotetag.domain.qualidade;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

public record DevolucaoId(String valor) {
    public DevolucaoId {
        exigir(preenchido(valor), "Identificador obrigatório");
    }
}
