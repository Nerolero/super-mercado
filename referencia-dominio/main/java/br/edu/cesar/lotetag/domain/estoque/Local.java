package br.edu.cesar.lotetag.domain.estoque;

import java.util.Arrays;

import br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException;

public enum Local {
    AREA_DE_VENDAS("Área de vendas"), DEPOSITO("Depósito"), CAMARA_FRIA("Câmara fria");

    private final String descricao;

    Local(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }

    public static Local deDescricao(String descricao) {
        return Arrays.stream(values()).filter(l -> l.descricao.equalsIgnoreCase(descricao)).findFirst()
                .orElseThrow(() -> new RegraDeNegocioException("Local desconhecido: " + descricao));
    }
}
