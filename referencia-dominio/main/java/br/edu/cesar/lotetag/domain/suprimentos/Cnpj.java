package br.edu.cesar.lotetag.domain.suprimentos;

import static br.edu.cesar.lotetag.domain.comum.Regras.exigir;

/** CNPJ guardado só com os 14 dígitos; a formatação fica na apresentação. */
public record Cnpj(String numero) {
    public Cnpj {
        exigir(numero != null, "Informe o CNPJ");
        numero = numero.replaceAll("\\D", "");
        exigir(numero.length() == 14, "CNPJ deve ter 14 dígitos");
    }

    public String formatado() {
        return numero.substring(0, 2) + "." + numero.substring(2, 5) + "." + numero.substring(5, 8) + "/"
                + numero.substring(8, 12) + "-" + numero.substring(12);
    }
}
