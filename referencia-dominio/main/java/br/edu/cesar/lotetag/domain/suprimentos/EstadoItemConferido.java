package br.edu.cesar.lotetag.domain.suprimentos;

import java.util.Arrays;

import br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException;

public enum EstadoItemConferido {
    OK("OK", true), DIVERGENCIA("Divergência", true), AVARIADO("Avariado", false), RECUSADO("Recusado", false);

    private final String descricao;
    private final boolean viraLote;

    EstadoItemConferido(String descricao, boolean viraLote) {
        this.descricao = descricao;
        this.viraLote = viraLote;
    }

    public String getDescricao() { return descricao; }

    public boolean viraLote() { return viraLote; }

    public static EstadoItemConferido deDescricao(String descricao) {
        return Arrays.stream(values()).filter(e -> e.descricao.equalsIgnoreCase(descricao)).findFirst()
                .orElseThrow(() -> new RegraDeNegocioException("Estado do item desconhecido: " + descricao));
    }
}
