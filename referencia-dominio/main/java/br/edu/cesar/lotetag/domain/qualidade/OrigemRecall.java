package br.edu.cesar.lotetag.domain.qualidade;

import java.util.Arrays;

import br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException;

public enum OrigemRecall {
    ANVISA("Anvisa"),
    FABRICANTE("Fabricante");

    private final String descricao;

    OrigemRecall(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }

    public static OrigemRecall deDescricao(String descricao) {
        return Arrays.stream(values()).filter(v -> v.descricao.equalsIgnoreCase(descricao)).findFirst()
                .orElseThrow(() -> new RegraDeNegocioException("Valor desconhecido: " + descricao));
    }
}
