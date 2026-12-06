package br.edu.cesar.lotetag.domain.suprimentos;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

/** Número da compra, no formato C-005. */
public record CompraId(String valor) {
    public CompraId {
        exigir(preenchido(valor), "Número da compra obrigatório");
    }
}
