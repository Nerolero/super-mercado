package br.edu.cesar.lotetag.domain.suprimentos;

import java.time.LocalDate;
import java.util.List;

/** O que a conferência decidiu: lotes a criar no Estoque e itens a devolver na Qualidade. */
public record ResultadoConferencia(CompraId compraId, LocalDate dataEntrega, List<LoteAReceber> lotesACriar,
                                   List<ItemADevolver> itensADevolver, int falta) {

    public record LoteAReceber(String produtoId, String numeroLote, LocalDate validade, int quantidade, String local) {
    }

    /** Item avariado ou recusado. A quantidade é a que chegou fisicamente, igual à prevista. */
    public record ItemADevolver(String produtoId, int quantidade, EstadoItemConferido estado) {
    }
}
