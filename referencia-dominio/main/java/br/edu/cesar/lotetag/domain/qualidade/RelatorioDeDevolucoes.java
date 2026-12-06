package br.edu.cesar.lotetag.domain.qualidade;

import java.util.*;

/** Serviço de domínio: agrupa unidades devolvidas por motivo. */
public final class RelatorioDeDevolucoes {
    private RelatorioDeDevolucoes() {
    }

    public static Map<MotivoDevolucao, Integer> unidadesPorMotivo(Collection<Devolucao> devolucoes) {
        Map<MotivoDevolucao, Integer> porMotivo = new EnumMap<>(MotivoDevolucao.class);
        devolucoes.forEach(d -> porMotivo.merge(d.getMotivo(), d.getQuantidade(), Integer::sum));
        return porMotivo;
    }
}
