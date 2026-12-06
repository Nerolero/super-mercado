package br.edu.cesar.lotetag.domain.estoque;

import static br.edu.cesar.lotetag.domain.comum.Regras.exigir;

public record CodigoDeBarras(String numero) {
    public CodigoDeBarras {
        exigir(numero != null && numero.matches("\\d{8,14}"), "Código de barras deve ter de 8 a 14 dígitos");
    }
}
