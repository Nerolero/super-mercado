package br.edu.cesar.lotetag.domain.comercial;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

/** A que a promoção se aplica. A referência é o identificador da categoria, do produto ou do lote. */
public record Alvo(TipoAlvo tipo, String referenciaId) {
    public Alvo {
        exigir(tipo != null, "Informe o tipo de alvo");
        exigir(preenchido(referenciaId), "Informe o alvo");
    }

    public boolean atinge(String loteId, String produtoId, String categoriaId) {
        return switch (tipo) {
            case LOTE -> referenciaId.equals(loteId);
            case PRODUTO -> referenciaId.equals(produtoId);
            case CATEGORIA -> referenciaId.equals(categoriaId);
        };
    }
}
