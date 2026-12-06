package br.edu.cesar.lotetag.domain.comercial;

import java.util.Arrays;

import br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException;

public enum TipoAlvo {
    CATEGORIA("Categoria"),
    PRODUTO("Produto"),
    LOTE("Lote");

    private final String descricao;

    TipoAlvo(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }

    public static TipoAlvo deDescricao(String descricao) {
        return Arrays.stream(values()).filter(v -> v.descricao.equalsIgnoreCase(descricao)).findFirst()
                .orElseThrow(() -> new RegraDeNegocioException("Valor desconhecido: " + descricao));
    }
}
