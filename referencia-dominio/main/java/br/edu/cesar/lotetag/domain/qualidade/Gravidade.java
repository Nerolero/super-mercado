package br.edu.cesar.lotetag.domain.qualidade;

import java.util.Arrays;

import br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException;

public enum Gravidade {
    ALTA("Alta"),
    MEDIA("Média"),
    BAIXA("Baixa");

    private final String descricao;

    Gravidade(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }

    public static Gravidade deDescricao(String descricao) {
        return Arrays.stream(values()).filter(v -> v.descricao.equalsIgnoreCase(descricao)).findFirst()
                .orElseThrow(() -> new RegraDeNegocioException("Valor desconhecido: " + descricao));
    }
}
