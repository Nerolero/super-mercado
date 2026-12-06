package br.edu.cesar.lotetag.domain.estoque;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

public record CategoriaId(String valor) {
    public CategoriaId {
        exigir(preenchido(valor), "Identificador obrigatório (Categoria)");
    }
}
