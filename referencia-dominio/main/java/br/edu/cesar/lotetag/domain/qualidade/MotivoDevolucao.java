package br.edu.cesar.lotetag.domain.qualidade;

import java.util.Arrays;

import br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException;

public enum MotivoDevolucao {
    AVARIADO("Avariado"),
    VENCIDO("Vencido"),
    RECALL("Recall"),
    RECUSADO_NA_CONFERENCIA("Recusado na conferência"),
    OUTRO("Outro");

    private final String descricao;

    MotivoDevolucao(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }

    public static MotivoDevolucao deDescricao(String descricao) {
        return Arrays.stream(values()).filter(v -> v.descricao.equalsIgnoreCase(descricao)).findFirst()
                .orElseThrow(() -> new RegraDeNegocioException("Valor desconhecido: " + descricao));
    }
}
