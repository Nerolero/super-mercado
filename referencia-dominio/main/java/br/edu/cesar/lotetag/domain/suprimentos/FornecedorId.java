package br.edu.cesar.lotetag.domain.suprimentos;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

public record FornecedorId(String valor) {
    public FornecedorId {
        exigir(preenchido(valor), "Identificador do fornecedor obrigatório");
    }
}
