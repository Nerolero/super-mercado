package br.edu.cesar.lotetag.domain.qualidade;

import java.util.Arrays;

import br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException;

public enum SituacaoDevolucao {
    ABERTA("Aberta"),
    ENVIADA_AO_FORNECEDOR("Enviada ao fornecedor"),
    CONCLUIDA("Concluída");

    private final String descricao;

    SituacaoDevolucao(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }

    public static SituacaoDevolucao deDescricao(String descricao) {
        return Arrays.stream(values()).filter(v -> v.descricao.equalsIgnoreCase(descricao)).findFirst()
                .orElseThrow(() -> new RegraDeNegocioException("Valor desconhecido: " + descricao));
    }
}
