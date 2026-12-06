package br.edu.cesar.lotetag.domain.estoque;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

public record ProdutoId(String valor) {
    public ProdutoId {
        exigir(preenchido(valor), "Identificador obrigatório (Produto)");
    }
}
