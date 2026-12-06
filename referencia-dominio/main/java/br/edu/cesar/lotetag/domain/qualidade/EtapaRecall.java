package br.edu.cesar.lotetag.domain.qualidade;

import java.util.Arrays;

import br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException;

public enum EtapaRecall {
    REGISTRADO("Registrado"),
    BLOQUEADO("Bloqueado"),
    RECOLHENDO("Recolhendo"),
    ENCERRADO("Encerrado");

    private final String descricao;

    EtapaRecall(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }

    public static EtapaRecall deDescricao(String descricao) {
        return Arrays.stream(values()).filter(v -> v.descricao.equalsIgnoreCase(descricao)).findFirst()
                .orElseThrow(() -> new RegraDeNegocioException("Valor desconhecido: " + descricao));
    }
}
