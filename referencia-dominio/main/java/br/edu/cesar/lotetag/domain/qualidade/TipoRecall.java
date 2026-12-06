package br.edu.cesar.lotetag.domain.qualidade;

import java.util.Arrays;

import br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException;

public enum TipoRecall {
    VOLUNTARIO("Voluntário"),
    DETERMINADO("Determinado");

    private final String descricao;

    TipoRecall(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }

    public static TipoRecall deDescricao(String descricao) {
        return Arrays.stream(values()).filter(v -> v.descricao.equalsIgnoreCase(descricao)).findFirst()
                .orElseThrow(() -> new RegraDeNegocioException("Valor desconhecido: " + descricao));
    }
}
