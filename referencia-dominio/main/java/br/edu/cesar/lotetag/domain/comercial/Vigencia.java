package br.edu.cesar.lotetag.domain.comercial;

import java.time.LocalDate;

import static br.edu.cesar.lotetag.domain.comum.Regras.exigir;

public record Vigencia(LocalDate inicio, LocalDate fim) {
    public Vigencia {
        exigir(inicio != null && fim != null, "Informe o início e o fim");
        exigir(fim.isAfter(inicio), "O fim deve ser depois do início");
    }

    public boolean contem(LocalDate dia) {
        return !dia.isBefore(inicio) && !dia.isAfter(fim);
    }

    public boolean sobrepoe(Vigencia outra) {
        return !outra.fim.isBefore(inicio) && !outra.inicio.isAfter(fim);
    }
}
