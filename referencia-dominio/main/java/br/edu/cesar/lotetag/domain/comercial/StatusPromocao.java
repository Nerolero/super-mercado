package br.edu.cesar.lotetag.domain.comercial;

import java.util.Arrays;

import br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException;

public enum StatusPromocao {
    AGENDADA("Agendada"),
    ATIVA("Ativa"),
    ENCERRADA("Encerrada"),
    CANCELADA("Cancelada");

    private final String descricao;

    StatusPromocao(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }

    public static StatusPromocao deDescricao(String descricao) {
        return Arrays.stream(values()).filter(v -> v.descricao.equalsIgnoreCase(descricao)).findFirst()
                .orElseThrow(() -> new RegraDeNegocioException("Valor desconhecido: " + descricao));
    }
}
