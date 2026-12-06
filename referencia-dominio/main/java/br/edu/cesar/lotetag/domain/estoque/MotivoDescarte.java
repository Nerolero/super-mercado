package br.edu.cesar.lotetag.domain.estoque;

import java.util.Arrays;

import br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException;

public enum MotivoDescarte {
    VENCIDO("Vencido"), AVARIADO("Avariado");

    private final String descricao;

    MotivoDescarte(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }

    public static MotivoDescarte deDescricao(String descricao) {
        return Arrays.stream(values()).filter(m -> m.descricao.equalsIgnoreCase(descricao)).findFirst()
                .orElseThrow(() -> new RegraDeNegocioException("Informe o motivo do descarte"));
    }
}
