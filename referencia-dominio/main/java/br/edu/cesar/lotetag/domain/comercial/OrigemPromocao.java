package br.edu.cesar.lotetag.domain.comercial;

import java.util.Arrays;

import br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException;

public enum OrigemPromocao {
    MANUAL("Manual"),
    TAREFA_RECORRENTE("Tarefa recorrente");

    private final String descricao;

    OrigemPromocao(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }

    public static OrigemPromocao deDescricao(String descricao) {
        return Arrays.stream(values()).filter(v -> v.descricao.equalsIgnoreCase(descricao)).findFirst()
                .orElseThrow(() -> new RegraDeNegocioException("Valor desconhecido: " + descricao));
    }
}
