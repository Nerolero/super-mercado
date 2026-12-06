package br.edu.cesar.lotetag.domain.qualidade;

import java.util.Arrays;

import br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException;

public enum DestinoFinal {
    DEVOLUCAO_AO_FORNECEDOR("Devolução ao fornecedor"),
    DESCARTE("Descarte");

    private final String descricao;

    DestinoFinal(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }

    public static DestinoFinal deDescricao(String descricao) {
        return Arrays.stream(values()).filter(v -> v.descricao.equalsIgnoreCase(descricao)).findFirst()
                .orElseThrow(() -> new RegraDeNegocioException("Valor desconhecido: " + descricao));
    }
}
